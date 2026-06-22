package com.digitalhuman.atv.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.digitalhuman.atv.R
import com.digitalhuman.atv.agent.AgentService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import java.io.IOException
import java.net.SocketTimeoutException
import android.text.Html

/**
 * 对话界面Fragment
 * 显示数字人和用户的对话历史
 */
class ConversationFragment : Fragment() {
    
    companion object {
        private const val TAG = "ConversationFragment"
        private const val MAX_MESSAGES = 200
    }
    
    private lateinit var messageListView: ListView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: Button
    private lateinit var statusTextView: TextView
    
    private var messageAdapter: ArrayAdapter<String>? = null
    private var agentService: AgentService? = null
    
    /** Current role prompt - loaded from assets via AgentRole, configurable */
    var currentRolePrompt: String = AgentRole.WELCOME.systemPrompt
    
    /** Guard: only one API call at a time */
    private var pendingJob: Job? = null
    private var isSending = false
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_conversation, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        messageListView = view.findViewById(R.id.messageListView)
        messageInput = view.findViewById(R.id.messageInput)
        sendButton = view.findViewById(R.id.sendButton)
        statusTextView = view.findViewById(R.id.statusText)
        
        messageAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            mutableListOf<String>()
        )
        messageListView.adapter = messageAdapter
        
        agentService = AgentService(requireContext())
        
        sendButton.setOnClickListener {
            sendMessage()
        }
        
        messageInput.setOnKeyListener { _, keyCode, event ->
            if (event.action == android.view.KeyEvent.ACTION_DOWN && keyCode == android.view.KeyEvent.KEYCODE_ENTER) {
                sendMessage()
                true
            } else {
                false
            }
        }
        
        loadDefaultRole()
    }
    
    private fun sendMessage() {
        if (isSending) {
            // Concurrent guard: drop request while another is in-flight
            return
        }
        val message = sanitizeInput(messageInput.text.toString())
        if (message.isEmpty()) return
        
        isSending = true
        sendButton.isEnabled = false
        
        addMessage("用户: $message")
        messageInput.text.clear()
        statusTextView.text = "AI正在思考..."
        
        pendingJob = lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    agentService?.getResponse(
                        systemPrompt = currentRolePrompt,
                        userMessage = message
                    ) ?: "服务未就绪"
                }
                addMessage("数字人: $response")
                statusTextView.text = "就绪"
            } catch (e: CancellationException) {
                // Fragment destroyed during request - silently ignore
                Log.d(TAG, "Request cancelled (fragment destroyed)")
            } catch (e: SocketTimeoutException) {
                addMessage("数字人: 请求超时，请检查网络连接")
                statusTextView.text = "超时"
            } catch (e: IOException) {
                addMessage("数字人: 网络异常，请检查网络设置")
                statusTextView.text = "网络错误"
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error in sendMessage", e)
                addMessage("数字人: 抱歉，服务暂时不可用")
                statusTextView.text = "错误"
            } finally {
                isSending = false
                if (isAdded) sendButton.isEnabled = true
            }
        }
    }
    
    private fun addMessage(text: String) {
        messageAdapter?.let { adapter ->
            // Prevent unbounded growth
            if (adapter.count >= MAX_MESSAGES) {
                adapter.remove(adapter.getItem(0))
            }
            adapter.add(text)
            adapter.notifyDataSetChanged()
            messageListView.postDelayed({
                messageListView.setSelection(adapter.count - 1)
            }, 100)
        }
    }
    

    /**
     * SECURITY: Sanitize user input to prevent XSS and injection attacks
     */
    private fun sanitizeInput(input: String): String {
        // Remove HTML/script tags
        var result = input.replace("<[^>]*>".toRegex(), "")
        
        // Remove dangerous characters
        result = result.replace("""[<>&"']""".toRegex(), "")
        
        // Limit length to prevent buffer overflow
        result = result.take(1000)
        
        return result.trim()
    }
    private fun loadDefaultRole() {
        statusTextView.text = "加载角色配置..."
        addMessage("系统: 欢迎使用ATV数字人应用！请选择一个角色开始对话。")
    }
    
    /** Update role prompt when user switches roles */
    fun updateRole(role: AgentRole) {
        try {
            currentRolePrompt = role.getEnrichedPrompt(requireContext())
        } catch (e: Exception) {
            currentRolePrompt = role.systemPrompt
        }
    }
    
    override fun onDestroyView() {
        // Cancel in-flight coroutine to prevent memory leak
        pendingJob?.cancel()
        pendingJob = null
        agentService?.shutdown()
        agentService = null
        super.onDestroyView()
    }
}
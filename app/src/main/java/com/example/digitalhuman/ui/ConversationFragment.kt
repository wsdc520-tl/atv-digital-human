package com.example.digitalhuman.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.digitalhuman.R
import com.example.digitalhuman.agent.AgentService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 对话界面Fragment
 * 显示数字人和用户的对话历史
 */
class ConversationFragment : Fragment() {
    
    private lateinit var messageListView: ListView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: Button
    private lateinit var statusTextView: TextView
    
    private var messageAdapter: ArrayAdapter<String>? = null
    private var agentService: AgentService? = null
    private val uiScope = CoroutineScope(Dispatchers.Main)
    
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
        val message = messageInput.text.toString().trim()
        if (message.isEmpty()) return
        
        addMessage("用户: $message")
        messageInput.text.clear()
        statusTextView.text = "AI正在思考..."
        
        uiScope.launch {
            try {
                val response = agentService?.getResponse(
                    systemPrompt = "你是餐厅的智能助手，友好地回答客人的问题。",
                    userMessage = message
                ) ?: "服务未就绪"
                addMessage("数字人: $response")
                statusTextView.text = "就绪"
            } catch (e: Exception) {
                addMessage("数字人: 抱歉，出了点问题")
                statusTextView.text = "错误"
            }
        }
    }
    
    private fun addMessage(text: String) {
        messageAdapter?.let {
            it.add(text)
            it.notifyDataSetChanged()
            messageListView.postDelayed({
                messageListView.setSelection(it.count - 1)
            }, 100)
        }
    }
    
    private fun loadDefaultRole() {
        statusTextView.text = "加载角色配置..."
        addMessage("系统: 欢迎使用ATV数字人应用！请选择一个角色开始对话。")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        agentService?.shutdown()
    }
}

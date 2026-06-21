
import os, json

project_root = r'D:\Docs\GenericAgent\temp\atv-digital-human'

print("="*60)
print("🔴 ATTACKER AUDIT: Finding Critical Vulnerabilities")
print("="*60)

findings = []

# 1. Check for hardcoded API keys/secrets in source code
def scan_for_secrets(filepath, description):
    issues = []
    try:
        with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
            lines = content.split('\n')
            for i, line in enumerate(lines, 1):
                # Check for common secret patterns
                if any(pattern in line.lower() for pattern in ['api_key=', 'apikey=', 'secret=', 'token=']):
                    if not any(skip in line.lower() for skip in ['placeholder', 'example', 'your_', 'changeme', 'TODO', 'config']):
                        issues.append(f"Line {i}: Potential secret in {line.strip()}")
    except Exception as e:
        pass
    return issues

# Scan all Kotlin/Java files
kotlin_files = []
for root, dirs, files in os.walk(os.path.join(project_root, 'app', 'src')):
    for f in files:
        if f.endswith('.kt') or f.endswith('.java'):
            kotlin_files.append(os.path.join(root, f))

secrets_found = []
for kf in kotlin_files:
    issues = scan_for_secrets(kf, kf)
    if issues:
        secrets_found.extend([(kf, i) for i in issues])

if secrets_found:
    print(f"\n⚠️  CRITICAL: Found {len(secrets_found)} potential hardcoded secrets:")
    for filepath, issue in secrets_found[:5]:
        print(f"   - {issue}")
    findings.append({"severity": "CRITICAL", "issue": "Hardcoded secrets", "count": len(secrets_found)})
else:
    print("\n✅ No hardcoded secrets detected in source code")

# 2. Check for debug flags in production builds
print("\n--- Debug Flags Check ---")
build_gradle = os.path.join(project_root, 'app', 'build.gradle.kts')
if os.path.exists(build_gradle):
    with open(build_gradle, 'r', encoding='utf-8') as f:
        build_content = f.read()
    if 'debuggable true' in build_content:
        print("⚠️  App is marked as debuggable in build config")
        findings.append({"severity": "WARNING", "issue": "Debuggable flag set"})
    else:
        print("✅ App is not marked as debuggable")

# 3. Check WebView security
print("\n--- WebView Security Audit ---")
main_activity = os.path.join(project_root, 'app', 'src', 'main', 'java', 'com', 'example', 'digitalhuman', 'MainActivity.kt')
if os.path.exists(main_activity):
    with open(main_activity, 'r', encoding='utf-8') as f:
        activity_content = f.read()
    
    if 'setWebContentsDebuggingEnabled(true)' in activity_content:
        print("⚠️  WebView debugging enabled (security risk in production)")
        findings.append({"severity": "HIGH", "issue": "WebView debugging enabled"})
    else:
        print("✅ WebView debugging not enabled")
    
    if 'javaScriptEnabled' in activity_content:
        print("ℹ️  JavaScript enabled in WebView (expected for this app)")
    
    # Check for dangerous methods
    dangerous_methods = ['addJavascriptInterface', 'setJavaScriptEnabled']
    for method in dangerous_methods:
        if method in activity_content:
            print(f"ℹ️  Found: {method}")

# 4. Check permission declarations
print("\n--- Permission Analysis ---")
manifest = os.path.join(project_root, 'app', 'src', 'main', 'AndroidManifest.xml')
if os.path.exists(manifest):
    with open(manifest, 'r', encoding='utf-8') as f:
        manifest_content = f.read()
    
    dangerous_permissions = ['READ_EXTERNAL_STORAGE', 'WRITE_EXTERNAL_STORAGE', 'CAMERA', 'RECORD_AUDIO']
    for perm in dangerous_permissions:
        if perm in manifest_content:
            print(f"⚠️  Dangerous permission declared: {perm}")
            findings.append({"severity": "INFO", "issue": f"Dangerous permission: {perm}"})
    
    if 'INTERNET' in manifest_content:
        print("ℹ️  INTERNET permission (required for AI calls)")

# 5. Check for SQL injection risks
print("\n--- SQL Injection Check ---")
sql_patterns = ['rawQuery', 'execSQL', 'insert(', 'delete(', 'update(']
sql_risks = []
for kf in kotlin_files:
    try:
        with open(kf, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
            for pattern in sql_patterns:
                if pattern in content and 'ContentProvider' not in kf:
                    sql_risks.append(f"{os.path.basename(kf)}: Contains {pattern}")
    except:
        pass

if sql_risks:
    print(f"⚠️  Found {len(sql_risks)} files with potential SQL operations:")
    for risk in sql_risks[:3]:
        print(f"   - {risk}")
else:
    print("✅ No direct SQL operations found (uses Room/ContentProvider)")

# 6. Check network security configuration
print("\n--- Network Security Config ---")
net_sec_config = os.path.join(project_root, 'app', 'src', 'main', 'res', 'xml', 'network_security_config.xml')
if os.path.exists(net_sec_config):
    with open(net_sec_config, 'r', encoding='utf-8') as f:
        net_sec = f.read()
    if 'cleartextTrafficPermitted="true"' in net_sec:
        print("⚠️  Cleartext traffic permitted (HTTP allowed)")
        findings.append({"severity": "HIGH", "issue": "Cleartext traffic allowed"})
    else:
        print("✅ Cleartext traffic restricted (HTTPS only)")
else:
    print("⚠️  No network security config found")

# 7. Check for sensitive data logging
print("\n--- Sensitive Data Logging Check ---")
logging_risks = []
for kf in kotlin_files:
    try:
        with open(kf, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
            if 'Log.d' in content or 'Log.i' in content:
                # Check if logging contains sensitive patterns
                lines = content.split('\n')
                for i, line in enumerate(lines):
                    if ('apiKey' in line or 'secret' in line or 'token' in line) and ('Log.' in line):
                        logging_risks.append(f"{os.path.basename(kf)}:{i+1}: Logging sensitive data")
    except:
        pass

if logging_risks:
    print(f"⚠️  Found {len(logging_risks)} places logging sensitive data:")
    for risk in logging_risks[:3]:
        print(f"   - {risk}")
else:
    print("✅ No sensitive data logging detected")

# 8. Check intent filters for security
print("\n--- Intent Filter Security ---")
if os.path.exists(manifest):
    # Check for exported activities/services
    import re
    exported_elements = re.findall(r'exported=["']true["']', manifest_content, re.IGNORECASE)
    if exported_elements:
        print(f"ℹ️  Found {len(exported_elements)} exported elements (check if necessary)")
    
    # Check for intent filter without permission
    intent_filters = manifest_content.count('<intent-filter>')
    if intent_filters > 0:
        print(f"ℹ️  Found {intent_filters} intent filters")

# 9. Check for hardcoded URLs that might be spoofable
print("\n--- URL Hardcoding Check ---")
url_hardcodes = []
for kf in kotlin_files:
    try:
        with open(kf, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
            urls = re.findall(r'https?://[^\s"']+
...[Truncated]...
', content)
            for url in urls:
                if 'openai' in url.lower() or 'anthropic' in url.lower():
                    url_hardcodes.append(url)
    except:
        pass

if url_hardcodes:
    print(f"⚠️  Found {len(url_hardcodes)} hardcoded AI provider URLs:")
    for url in url_hardcodes[:3]:
        print(f"   - {url}")

# Summary
print("\n" + "="*60)
print("📊 ATTACKER AUDIT SUMMARY")
print("="*60)
print(f"Total findings: {len(findings)}")
for finding in findings:
    print(f"  [{finding['severity']}] {finding['issue']}")

if not findings:
    print("\n✅ No critical security issues found!")
    print("Application appears secure against common attack vectors.")
else:
    critical = [f for f in findings if f['severity'] in ['CRITICAL', 'HIGH']]
    if critical:
        print(f"\n⚠️  {len(critical)} critical/high severity issues need attention")
    else:
        print(f"\nℹ️  {len(findings)} informational findings (non-critical)")

# Save findings
output_path = os.path.join(project_root, 'attacker_audit_results_v2.json')
with open(output_path, 'w', encoding='utf-8') as f:
    json.dump({
        "timestamp": "2026-06-22",
        "total_findings": len(findings),
        "critical_count": len([f for f in findings if f['severity'] in ['CRITICAL', 'HIGH']]),
        "findings": findings
    }, f, indent=2)
print(f"\nResults saved to: {output_path}")

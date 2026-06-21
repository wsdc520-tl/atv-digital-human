import subprocess
import os

os.environ['JAVA_HOME'] = r"C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
os.environ['PATH'] = os.environ['JAVA_HOME'] + r'\bin;' + os.environ['PATH']

project_dir = r"D:\Docs\GenericAgent\temp\atv-digital-human"
log_file = os.path.join(project_dir, "build_log.txt")

print("=== Cleaning build cache ===")
subprocess.run(['gradle', 'clean'], cwd=project_dir, capture_output=True)

print("=== Running gradle build ===")
with open(log_file, 'w', encoding='utf-8') as f:
    process = subprocess.Popen(
        ['gradle', ':app:assembleDebug'],
        stdout=f,
        stderr=subprocess.STDOUT,
        cwd=project_dir
    )
    process.wait()
    exit_code = process.returncode

with open(log_file, 'r', encoding='utf-8') as f:
    lines = f.readlines()

print(f"Exit code: {exit_code}")
print(f"Total lines: {len(lines)}")

# Check for errors
error_lines = [l for l in lines if 'FAILED' in l or 'error:' in l.lower()]
print(f"Errors/Failures found: {len(error_lines)}")
for el in error_lines[:5]:
    print(f"  {el.strip()}")

apk_path = os.path.join(project_dir, "app", "build", "outputs", "apk", "debug", "app-debug.apk")
if os.path.exists(apk_path):
    apk_size = os.path.getsize(apk_path)
    print(f"\nSUCCESS! APK created: {apk_size / 1024 / 1024:.2f} MB")
else:
    print(f"\nAPK not found at: {apk_path}")
    print("\nLast 15 lines:")
    for line in lines[-15:]:
        print(line.rstrip())

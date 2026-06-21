import subprocess
import os

os.environ['JAVA_HOME'] = r"C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
os.environ['PATH'] = os.environ['JAVA_HOME'] + r'\bin;' + os.environ['PATH']

project_dir = r"D:\Docs\GenericAgent\temp\atv-digital-human"
log_file = os.path.join(project_dir, "build_log.txt")

print("=== Cleaning build cache ===")
subprocess.run(['gradle', 'clean'], cwd=project_dir,
               capture_output=True, text=True)

print("=== Building APK ===")
result = subprocess.run(
    ['gradle', ':app:assembleDebug'],
    cwd=project_dir,
    capture_output=True,
    text=True,
    timeout=350
)

with open(log_file, 'w', encoding='utf-8') as f:
    f.write(result.stdout)
    f.write(result.stderr)

lines = result.stdout.splitlines()
print(f"Build exit code: {result.returncode}")
print(f"Total lines: {len(lines)}")

errors = [l for l in lines if 'error' in l.lower() or 'fail' in l.lower()]
print(f"Errors/failures found: {len(errors)}")
for el in errors[:5]:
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

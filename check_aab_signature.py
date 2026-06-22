import zipfile
import os

aab_path = r"D:\Docs\GenericAgent\temp\atv-digital-human\app\build\outputs\bundle\release\app-release.aab"
output_dir = "temp_extract_base"

if os.path.exists(output_dir):
    import shutil
    shutil.rmtree(output_dir)
os.makedirs(output_dir, exist_ok=True)

print(f"Opening AAB: {aab_path}")
print(f"AAB size: {os.path.getsize(aab_path)/(1024*1024):.2f} MB")

with zipfile.ZipFile(aab_path, 'r') as zip_ref:
    entries = zip_ref.namelist()
    
    # Find base.apk
    base_apk_entry = None
    for entry in entries:
        if 'base.apk' in entry:
            base_apk_entry = entry
            break
    
    if base_apk_entry:
        print(f"\nFound base.apk at: {base_apk_entry}")
        zip_ref.extract(base_apk_entry, output_dir)
        
        extracted_file = os.path.join(output_dir, base_apk_entry)
        target_file = os.path.join(output_dir, 'base.apk')
        if os.path.exists(extracted_file):
            os.rename(extracted_file, target_file)
            size_mb = os.path.getsize(target_file) / (1024*1024)
            print(f"Extracted to: {target_file}")
            print(f"Size: {size_mb:.2f} MB")
            
            # Check signature in base.apk
            with zipfile.ZipFile(target_file, 'r') as apk_zip:
                meta_inf = [f for f in apk_zip.namelist() if f.startswith('META-INF/') and not f.endswith('/')]
                print(f"\nMETA-INF entries in base.apk ({len(meta_inf)} files):")
                for m in meta_inf:
                    print(f"  {m}")
                    
                sig_files = [f for f in meta_inf if any(f.endswith(ext) for ext in ['.RSA', '.SF', '.DSA', '.EC'])]
                if sig_files:
                    print(f"\n✓ Signature files found:")
                    for s in sig_files:
                        size_kb = apk_zip.getinfo(s).file_size / 1024
                        print(f"  {s} ({size_kb:.2f} KB)")
                else:
                    print(f"\n✗ WARNING: No signature files in base.apk!")
    else:
        print("\nbase.apk NOT found in AAB")
        print("\nAll AAB entries (first 50):")
        for e in sorted(entries)[:50]:
            print(f"  {e}")

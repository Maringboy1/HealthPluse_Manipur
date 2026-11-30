#!/usr/bin/env python3
"""
HealthPulse Manipur - Fast Wireless APK Server & Terminal QR Code Generator
Serves the debug APK over local Wi-Fi and renders an ASCII QR code for phone cameras.
"""

import http.server
import os
import socket
import socketserver
import subprocess
import sys

PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

def get_local_ip():
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
        s.close()
        return ip
    except Exception:
        return "127.0.0.1"

def find_apk_path():
    candidates = [
        "app/build/outputs/apk/user/debug/app-user-debug.apk",
        "../app/build/outputs/apk/user/debug/app-user-debug.apk",
        os.path.join(PROJECT_ROOT, "app/build/outputs/apk/user/debug/app-user-debug.apk"),
        "HealthPulse_Manipur.apk",
        "HealthPluse_Manipur.apk",
        "app/build/outputs/apk/admin/debug/app-admin-debug.apk",
        "app/build/outputs/apk/debug/app-debug.apk",
        "../app/build/outputs/apk/debug/app-debug.apk",
        os.path.join(PROJECT_ROOT, "app/build/outputs/apk/debug/app-debug.apk")
    ]
    for path in candidates:
        if os.path.exists(path):
            return os.path.abspath(path)
    return None

class ApkHttpHandler(http.server.SimpleHTTPRequestHandler):
    apk_path = None
    download_url = ""

    def do_HEAD(self):
        if self.path in ("/", "/index.html"):
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
        elif self.path in ("/app-debug.apk", "/app-debug.apk/"):
            if not self.apk_path or not os.path.exists(self.apk_path):
                self.send_error(404, "APK not found")
                return
            self.send_response(200)
            self.send_header("Content-Type", "application/vnd.android.package-archive")
            self.send_header("Content-Disposition", 'attachment; filename="HealthPulse_Manipur.apk"')
            self.send_header("Content-Length", str(os.path.getsize(self.apk_path)))
            self.end_headers()
        else:
            self.send_error(404, "Not Found")

    def do_GET(self):
        if self.path in ("/", "/index.html"):
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
            size_mb = f"{os.path.getsize(self.apk_path) / (1024 * 1024):.1f} MB" if self.apk_path else "26 MB"
            html = f"""<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HealthPulse Manipur - Install App</title>
    <style>
        body {{
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
            background: #0f172a;
            color: #f8fafc;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            margin: 0;
            padding: 20px;
            box-sizing: border-box;
        }}
        .card {{
            background: #1e293b;
            border: 1px solid #334155;
            border-radius: 24px;
            padding: 32px 24px;
            max-width: 420px;
            width: 100%;
            text-align: center;
            box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.4);
        }}
        .badge {{
            display: inline-block;
            background: rgba(16, 185, 129, 0.15);
            color: #10b981;
            padding: 6px 14px;
            border-radius: 9999px;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.5px;
            margin-bottom: 16px;
            border: 1px solid rgba(16, 185, 129, 0.3);
        }}
        h1 {{
            font-size: 22px;
            font-weight: 800;
            margin: 0 0 8px 0;
            color: #ffffff;
        }}
        p {{
            color: #94a3b8;
            font-size: 14px;
            line-height: 1.5;
            margin: 0 0 24px 0;
        }}
        .btn {{
            display: block;
            background: #0284c7;
            color: #ffffff;
            text-decoration: none;
            padding: 16px 24px;
            border-radius: 9999px;
            font-size: 16px;
            font-weight: 700;
            transition: all 0.2s ease;
            box-shadow: 0 10px 15px -3px rgba(2, 132, 199, 0.4);
        }}
        .btn:hover {{
            background: #0369a1;
        }}
        .info {{
            margin-top: 18px;
            font-size: 12px;
            color: #64748b;
        }}
    </style>
</head>
<body>
    <div class="card">
        <div class="badge">TEST BUILD READY</div>
        <h1>HealthPulse Manipur</h1>
        <p>Rural Health Companion with Medical AI Chat, 108 SOS Transport, and Meetei Mayek Voice Alerts.</p>
        <a class="btn" href="/app-debug.apk" download="HealthPulse_Manipur.apk">
            Download &amp; Install ({size_mb})
        </a>
        <div class="info">
            Package: com.example.hackathon<br>
            Version: Debug v1.0 • Android 7.0+
        </div>
    </div>
</body>
</html>"""
            self.wfile.write(html.encode("utf-8"))
        elif self.path in ("/app-debug.apk", "/app-debug.apk/"):
            if not self.apk_path or not os.path.exists(self.apk_path):
                self.send_error(404, "APK file not found. Please build with ./gradlew assembleUserDebug")
                return
            self.send_response(200)
            self.send_header("Content-Type", "application/vnd.android.package-archive")
            self.send_header("Content-Disposition", 'attachment; filename="HealthPulse_Manipur.apk"')
            self.send_header("Content-Length", str(os.path.getsize(self.apk_path)))
            self.end_headers()
            with open(self.apk_path, "rb") as f:
                while chunk := f.read(65536):
                    self.wfile.write(chunk)
        else:
            self.send_error(404, "Not Found")

def main():
    apk_path = find_apk_path()
    if not apk_path:
        print("[!] User debug APK not found. Building now with ./gradlew assembleUserDebug...")
        res = subprocess.call([os.path.join(PROJECT_ROOT, "gradlew"), "assembleUserDebug"], cwd=PROJECT_ROOT)
        if res != 0:
            print("[x] Build failed. Fix compiler errors and try again.")
            sys.exit(1)
        apk_path = find_apk_path()

    local_ip = get_local_ip()
    port = 8080

    for test_port in range(8080, 8095):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            if s.connect_ex((local_ip, test_port)) != 0:
                port = test_port
                break

    url = f"http://{local_ip}:{port}/"
    apk_url = f"http://{local_ip}:{port}/app-debug.apk"

    ApkHttpHandler.apk_path = apk_path
    ApkHttpHandler.download_url = apk_url

    print("=" * 64)
    print(" HEALTHPULSE MANIPUR - FAST WIRELESS APP INSTALLER")
    print("=" * 64)
    print(f"\n[+] Local IP: {local_ip}")
    print(f"[+] Download Link: {url}")
    print(f"[+] APK File: {apk_path} ({os.path.getsize(apk_path) / (1024 * 1024):.1f} MB)")
    print("\n[+] POINT YOUR SMARTPHONE CAMERA AT THIS QR CODE:")
    print("-" * 64)

    try:
        import qrcode
        qr = qrcode.QRCode(border=2)
        qr.add_data(url)
        qr.make(fit=True)
        qr.print_ascii(invert=False)
    except Exception:
        print(f"Open in phone browser: {url}")

    print("-" * 64)
    print("1. Scan the QR code with your phone camera or Google Lens.")
    print("2. Tap the link to open the install page.")
    print("3. Tap 'Download & Install' to install directly on your phone.")
    print("\nPress Ctrl+C to stop the server when done.")
    print("=" * 64 + "\n")

    socketserver.TCPServer.allow_reuse_address = True
    with socketserver.TCPServer((local_ip, port), ApkHttpHandler) as httpd:
        try:
            httpd.serve_forever()
        except KeyboardInterrupt:
            print("\nServer stopped.")

if __name__ == "__main__":
    main()

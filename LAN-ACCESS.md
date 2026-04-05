# LAN Access Guide

Access SchnitzelTourney from other devices on your local network (phones, tablets, other PCs).

## Prerequisites

- Docker Compose is running (`docker compose up`)
- Frontend is accessible at `http://localhost` on the host machine
- All devices must be on the same local network (Wi-Fi or wired)

## Find Your Host IP Address

### Windows (PowerShell)

```powershell
ipconfig | findstr /i "IPv4"
```

Look for the IPv4 address on your active network adapter (usually `192.168.x.x` or `10.x.x.x`).

### Windows (Command Prompt)

```cmd
ipconfig
```

Look for "IPv4 Address" under your active adapter.

### macOS

```bash
ipconfig getifaddr en0
```

`en0` is Wi-Fi. Use `en1` for Ethernet if applicable.

### Linux

```bash
hostname -I | awk '{print $1}'
```

Or:

```bash
ip addr show | grep "inet " | grep -v 127.0.0.1 | awk '{print $2}' | cut -d/ -f1
```

## Access from Other Devices

On any device (phone, tablet, PC) connected to the same network, open a browser and navigate to:

```
http://<HOST_IP>
```

Example: If the host IP is `192.168.1.100`, go to `http://192.168.1.100`

## Firewall Configuration

Your firewall may block incoming connections on port 80. Follow the instructions for your operating system.

### Windows Firewall

This is the most common case since the project runs on Windows with Docker Desktop.

**PowerShell (run as Administrator):**

```powershell
# Allow incoming connections on port 80
New-NetFirewallRule -DisplayName "SchnitzelTourney" -Direction Inbound -Port 80 -Protocol TCP -Action Allow
```

**Or via GUI:** Windows Defender Firewall > Advanced Settings > Inbound Rules > New Rule > Port > TCP 80 > Allow.

**To remove when done:**

```powershell
Remove-NetFirewallRule -DisplayName "SchnitzelTourney"
```

### macOS Firewall

macOS firewall is application-based, not port-based:

- If firewall is enabled: System Preferences > Security & Privacy > Firewall > Firewall Options > Add Docker to allow incoming connections
- Alternatively, temporarily disable the firewall for testing

### Linux (ufw)

```bash
sudo ufw allow 80/tcp
```

To remove:

```bash
sudo ufw delete allow 80/tcp
```

### Linux (firewalld)

```bash
sudo firewall-cmd --add-port=80/tcp --permanent
sudo firewall-cmd --reload
```

## Troubleshooting

- **"Connection refused"**: Check that Docker Compose is running and port 80 is mapped. Run `docker compose ps` to verify the frontend container is up.
- **"Connection timed out"**: Firewall is blocking the connection. Follow the Firewall Configuration section above.
- **"Page loads but API calls fail"**: Ensure the backend container is healthy. Run `docker compose ps` and check that the backend shows "healthy" or "running".
- **WSL2 note**: Docker Desktop on Windows with WSL2 automatically forwards ports from WSL to the Windows host. No additional WSL port forwarding is needed.

## Security Note

- The firewall rule allows ANY device on your network to access the app on port 80.
- Only use on trusted networks (home, office).
- Remove the firewall rule when not actively using the app with other devices.

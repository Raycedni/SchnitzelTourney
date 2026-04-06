# SchnitzelTourney

A web application for creating and managing tournament brackets. Create tournaments, assign participants, generate brackets with smart seeding strategies, and track results -- all through a clean interface available in German and English.

---

## Installation Guide

This guide walks you through installing SchnitzelTourney from scratch, assuming you have never used Docker before. Follow each step in order.

### Step 1: Install Docker Desktop

Docker Desktop is the program that runs the application. Download and install it for your operating system:

1. Go to https://www.docker.com/products/docker-desktop/
2. Click **Download for Windows** (or Mac/Linux if applicable)
3. Run the downloaded installer
4. **Windows users:** During installation, if asked about WSL 2, select **Yes** / **Install WSL 2**. This is required.
5. Restart your computer when prompted
6. After restarting, open **Docker Desktop** from your Start menu
7. Wait until the Docker Desktop window shows **"Docker Desktop is running"** (a green indicator in the bottom-left corner). This may take a minute on first launch.

> **Tip:** If Windows asks you to enable "Hyper-V" or "Virtual Machine Platform", click Yes and restart again. Docker needs these features to work.

### Step 2: Download SchnitzelTourney

You need to get the project files onto your computer. There are two ways:

**Option A -- Download as ZIP (easiest):**

1. Go to the project page on GitHub
2. Click the green **Code** button
3. Click **Download ZIP**
4. Extract the ZIP file to a folder you can find easily, e.g. `C:\SchnitzelTourney`

**Option B -- Using Git (if you have it installed):**

Open a terminal (PowerShell on Windows, Terminal on Mac) and run:

```
git clone <repository-url>
```

### Step 3: Set Up the Configuration File

The application needs a small configuration file for database passwords.

1. Open the folder where you extracted/cloned SchnitzelTourney
2. Find the file named `.env.example`
3. **Copy** this file and rename the copy to `.env` (just `.env`, nothing else)
   - **Windows:** In File Explorer, you may need to enable "Show file extensions" under View > Show > File name extensions
4. Open the `.env` file with a text editor (Notepad works fine)
5. You will see:
   ```
   DB_ROOT_PASSWORD=changeme_root
   DB_USER=schnitzeltourney
   DB_PASSWORD=changeme_app
   ```
6. Replace `changeme_root` and `changeme_app` with passwords of your choice, or leave them as-is for local use. Example:
   ```
   DB_ROOT_PASSWORD=mySecretRoot123
   DB_USER=schnitzeltourney
   DB_PASSWORD=mySecretApp456
   ```
7. Save the file

> **Important:** Do not change `DB_USER=schnitzeltourney` unless you know what you are doing. The application expects this username.

### Step 4: Start the Application

1. Make sure **Docker Desktop is running** (check the system tray / taskbar for the Docker whale icon)
2. Open a terminal in the SchnitzelTourney folder:
   - **Windows:** Open the folder in File Explorer, click the address bar at the top, type `powershell`, and press Enter
   - **Mac/Linux:** Open Terminal and navigate to the folder with `cd /path/to/SchnitzelTourney`
3. Run this command:
   ```
   docker compose up --build
   ```
4. Wait for the process to finish. The **first time** will take several minutes because Docker needs to download and build everything. You will see a lot of text scrolling by -- this is normal.
5. When you see log lines from `schnitzeltourney-backend` that include `Started SchnitzelTourneyApplication`, the application is ready.

### Step 5: Open the Application

Open your web browser and go to:

```
http://localhost
```

That's it! SchnitzelTourney is now running on your computer.

---

## Stopping the Application

To stop the application, go back to the terminal where it is running and press `Ctrl + C`. Wait a few seconds for the containers to shut down.

Alternatively, run:

```
docker compose down
```

Your data (tournaments, users, etc.) is saved and will still be there next time you start the application.

## Starting Again Later

After the first-time setup, you only need to:

1. Make sure Docker Desktop is running
2. Open a terminal in the SchnitzelTourney folder
3. Run:
   ```
   docker compose up
   ```
   (No `--build` needed unless the code has changed)

## Accessing from Other Devices (Phones, Tablets)

You can access SchnitzelTourney from other devices on the same Wi-Fi network. See [LAN-ACCESS.md](LAN-ACCESS.md) for detailed instructions.

**Quick version:**

1. Find your computer's IP address:
   - **Windows:** Open PowerShell and run `ipconfig | findstr /i "IPv4"`
   - Look for an address like `192.168.x.x`
2. On your phone/tablet, open a browser and go to `http://192.168.x.x`
3. If it does not connect, you may need to allow port 80 through your firewall (see [LAN-ACCESS.md](LAN-ACCESS.md))

## Resetting Everything

If you want to start completely fresh (delete all data):

```
docker compose down -v
```

The `-v` flag removes the database volume, wiping all stored data. The next `docker compose up --build` will start with a clean database.

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `docker compose` command not found | Make sure Docker Desktop is installed and running. On older systems, try `docker-compose` (with a hyphen) instead. |
| "Port 80 already in use" | Another program is using port 80. Close it, or edit `docker-compose.yml` and change `"80:80"` to `"3000:80"`, then access the app at `http://localhost:3000`. |
| "Port 8080 already in use" | Another program is using port 8080. Close it, or edit `docker-compose.yml` and change `"8080:8080"` to `"8081:8080"`. |
| Application starts but shows a blank page | Wait 30 seconds and refresh. The backend may still be starting up. |
| Database errors on startup | Run `docker compose down -v` then `docker compose up --build` to reset the database. |
| Docker Desktop says "WSL 2 not installed" | Open PowerShell as Administrator and run: `wsl --install`, then restart your computer. |
| Changes to `.env` not taking effect | Run `docker compose down` then `docker compose up --build` to pick up new environment variables. |

## Tech Stack

- **Frontend:** Vue 3 + TypeScript, served by Nginx
- **Backend:** Spring Boot 3.5 (Java 21) REST API
- **Database:** MariaDB
- **Infrastructure:** Docker Compose

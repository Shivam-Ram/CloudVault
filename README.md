# ☁️ CloudVault

**CloudVault** is a secure, cloud-native personal document storage web application built with **Java 21**, **Spring Boot 3**, **Spring Security**, and **Thymeleaf**, backed by **Amazon S3** for object storage and deployed on **AWS EC2 (Ubuntu)** behind **Nginx** with **Let's Encrypt HTTPS**.

## 🌐 Live Demo
- **URL:** [https://shivam-cloudvault.duckdns.org/login](https://shivam-cloudvault.duckdns.org/login)
- **Demo Credentials:** `admin` / `cloud123`

## ✨ Features
- **Secure Authentication:** Login-protected dashboard powered by Spring Security.
- **Amazon S3 Integration:** Upload (up to 25 MB), list, and delete files directly inside a private S3 bucket (`shivam-ram-cloudvault-2026`).
- **5-Minute Presigned URLs:** Generates temporary, cryptographically signed download links so the S3 bucket stays completely private.
- **Real-Time Bucket Stats:** Displays bucket name, region (`ap-southeast-2`), and object count in a dark-mode dashboard.
- **Production HTTPS Deployment:** Hosted on AWS EC2 with Nginx reverse proxy, DuckDNS domain routing, and automated Let's Encrypt SSL certificates.

## 🛠️ Tech Stack
| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 3, Spring Security, Maven |
| **Frontend** | Thymeleaf, HTML5, CSS3 (Dark Mode UI) |
| **Cloud Storage** | Amazon S3 (AWS SDK v2, Presigned URLs) |
| **Cloud Compute** | AWS EC2 (Ubuntu Linux) |
| **Networking & SSL** | Nginx Reverse Proxy, DuckDNS, Let's Encrypt (Certbot) |

## 🏗️ Architecture Overview
1. User accesses `https://shivam-cloudvault.duckdns.org` over HTTPS (Port `443`).
2. **Nginx** terminates SSL and reverse-proxies requests to the Spring Boot app running on `localhost:8081`.
3. **Spring Boot** authenticates the user and communicates with the private **Amazon S3** bucket using IAM credentials.
4. On download, the backend generates a **5-minute S3 Presigned URL** so the browser streams the file directly from AWS S3.

## ⚙️ Local Setup
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/Shivam-Ram/CloudVault.git](https://github.com/Shivam-Ram/CloudVault.git)
   cd CloudVault

# ☁️ AWS EC2 Deployment Guide

This guide explains how to run your Dockerized Java web application on an **AWS EC2** instance. The same workflow applies to both the warm‑up Spring Boot app and your final custom IoC framework.

---

## 1️⃣ Prerequisites

Before you start, make sure you have:

- A working **Docker image** pushed to Docker Hub (for example `youruser/firstspringwebapprepo:latest`).
- An **AWS account** with permissions to create EC2 instances and security groups.
- **SSH** configured on your machine (e.g., OpenSSH client).

---

## 2️⃣ Create an EC2 Instance

1. Log in to the **AWS Management Console** and go to **EC2**.
2. Click **Launch instance**.
3. Choose an AMI:
   - Amazon Linux 2023 (recommended) or Ubuntu Server 22.04.
4. Choose an instance type (e.g., `t2.micro` for free‑tier‑eligible accounts).
5. Create or select an SSH key pair.
6. Configure the **Security Group**:
   - Allow **SSH** from your IP: TCP port **22**.
   - Allow **HTTP** to your application: TCP port **42000** (or the host port you plan to use).
7. Launch the instance.

Recommended screenshots:

- `images/aws_ec2_list.png` – instance list with your instance running.
- `images/aws_security_group.png` – inbound rules showing ports 22 and 42000.

---

## 3️⃣ Connect to the Instance via SSH

From your local terminal:

```bash
ssh -i /path/to/your-key.pem ec2-user@<ec2-public-dns>
```

- On Ubuntu AMIs the default user is often `ubuntu` instead of `ec2-user`.
- You can find the **Public IPv4 DNS** in the EC2 console.

Recommended screenshot: `images/aws_ssh_connect.png`.

---

## 4️⃣ Install and Configure Docker

### Amazon Linux (yum)

```bash
sudo yum update -y
sudo yum install docker -y

# Start Docker service
sudo service docker start

# Add current user to the docker group
sudo usermod -a -G docker ec2-user
```

Then **log out** and log in again for the group change to take effect:

```bash
exit
ssh -i /path/to/your-key.pem ec2-user@<ec2-public-dns>
```

Verify Docker:

```bash
docker --version
docker ps
```

For Ubuntu, replace the install step with:

```bash
sudo apt-get update -y
sudo apt-get install -y docker.io
sudo usermod -aG docker ubuntu
sudo systemctl enable --now docker
```

---

## 5️⃣ Pull and Run Your Image

Log into Docker Hub (only needed if the repo is private):

```bash
docker login
```

Pull the image you previously pushed from your local machine:

```bash
docker pull youruser/firstspringwebapprepo:latest
```

Run the container mapping **container port 6000** to **host port 42000**:

```bash
docker run -d -p 42000:6000 --name firstdockerimageaws \
  youruser/firstspringwebapprepo:latest
```

Check that it is running:

```bash
docker ps
```

Example output:

```text
CONTAINER ID   IMAGE                               COMMAND                  STATUS   PORTS                       NAMES
abcd1234efgh   youruser/firstspringwebapprepo:latest   "java -cp ./classes:…"   Up      0.0.0.0:42000->6000/tcp   firstdockerimageaws
```

Capture `images/aws_docker_ps.png`.

---

## 6️⃣ Open the Application from Your Browser

From your local machine, open:

```text
http://<ec2-public-dns>:42000/greeting
```

or (for your framework) another endpoint such as:

```text
http://<ec2-public-dns>:42000/hello
```

You should see the same response that you get locally.

Screenshot suggestion: `images/aws_remote_greeting.png`.

---

## 7️⃣ Graceful Shutdown and Lifecycle

To stop the container without destroying it:

```bash
docker stop firstdockerimageaws
```

To start it again later:

```bash
docker start firstdockerimageaws
```

To remove it completely:

```bash
docker rm -f firstdockerimageaws
```

When your own framework implements a **shutdown hook**, observe how it behaves when the container is stopped:

- Existing connections finish.
- The main loop exits cleanly.
- Thread pools are shut down.

Document these observations in your main `README.md`.

---

## 8️⃣ Common Troubleshooting

- **Cannot connect from browser**
  - Check that `docker ps` shows the container listening on `0.0.0.0:42000->6000/tcp`.
  - Verify that the EC2 security group allows inbound traffic on port 42000.
  - Ensure the instance’s **Network ACLs** are not blocking the traffic.

- **Permission denied when running docker**
  - You may have forgotten to add your user to the `docker` group or to re‑login after doing so.

- **Image not found**
  - Confirm the image name and tag (`docker images` locally and in Docker Hub).
  - Re‑run `docker pull youruser/firstspringwebapprepo:latest`.

When all these steps work and are supported by screenshots, your AWS part of the workshop is complete.

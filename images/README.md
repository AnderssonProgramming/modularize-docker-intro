# Evidence Checklist

Place all workshop screenshots in this folder using these exact filenames.

## Local

- [ ] `mvn_build_success.png` - `mvn clean install` with `BUILD SUCCESS`.
- [ ] `local_greeting.png` - `http://localhost:6000/greeting?name=World` response.
- [ ] `test_results.png` - `mvn test` output showing executed tests and success.

## Docker

- [ ] `docker_images.png` - `docker images` listing your app image.
- [ ] `docker_ps.png` - three running app containers.
- [ ] `docker_dashboard.png` - Docker Desktop overview.
- [ ] `docker_compose_services.png` - `web` and `db` services from compose.

## Docker Hub

- [ ] `dockerhub_repo.png` - repository and `latest` tag visible.

## AWS EC2

- [ ] `aws_ec2_list.png` - running EC2 instance.
- [ ] `aws_security_group.png` - inbound rules (22 and app port).
- [ ] `aws_ssh_connect.png` - SSH terminal session.
- [ ] `aws_docker_ps.png` - running container on EC2.
- [ ] `aws_remote_greeting.png` - remote browser request to EC2 endpoint.

## Video

- [ ] `deployment_demo.mp4` (or link in main README) showing local, Docker, Docker Hub, and AWS deployment flow.

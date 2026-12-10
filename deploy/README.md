# Runstack deployment

This directory is a self-contained Docker Compose deployment for a Raspberry Pi
running a 64-bit OS. Docker Engine with the Compose plugin must be installed on
the Pi.

The current Jenkins-based deployment process, including the Jenkins server and
Docker agent configuration, is documented in the
[runstack-deployment repository](https://github.com/joelhari/runstack-deployment).

## Build locally

From the repository root:

```sh
./deploy/build.sh
```

The script builds and tests the Spring Boot backend, creates the Angular
production build, and copies both artifacts into this directory.

## Deploy to the Pi

After the first-run configuration below, build, copy, and start the complete
application with one command:

```sh
./deploy/deploy-to-pi.sh pi@raspberrypi.local /home/pi/runstack
```

To only build and copy without starting containers:

```sh
./deploy/copy-to-pi.sh pi@raspberrypi.local /home/pi/runstack
```

On the first deployment, connect to the Pi and configure secrets after copying:

```sh
cd /home/pi/runstack
cp .env.example .env
nano .env
./start.sh
```

Future deployments can use `deploy-to-pi.sh`; the existing remote `.env` and
database volume are not overwritten.

Then open `http://raspberrypi.local/`, or use the Pi's IP address. Subsequent
deployments preserve `.env` and PostgreSQL data; run `./start.sh` again after
copying the new bundle.

Useful commands:

```sh
docker compose logs -f
docker compose ps
docker compose down
```

`docker compose down` keeps the database volume. Do not add `--volumes` unless
you intentionally want to delete all application data.

terraform {
  required_version = ">= 1.5.0"
  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0.0"
    }
  }
}

provider "docker" {}

resource "docker_network" "csv_network" {
  name = "csv_challenge_network"
}

resource "docker_image" "postgres" {
  name = "postgres:16-alpine"
}

resource "docker_container" "postgres" {
  name  = "csv_postgres_tf"
  image = docker_image.postgres.image_id

  env = [
    "POSTGRES_DB=csv_challenge_db",
    "POSTGRES_USER=postgres_user",
    "POSTGRES_PASSWORD=postgres_password"
  ]

  ports {
    internal = 5432
    external = 5432
  }

  networks_advanced {
    name = docker_network.csv_network.name
  }
}

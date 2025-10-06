# 🚀 Trade Instructions Capture Service

A production-ready Spring Boot microservice for processing trade instructions from multiple sources (file uploads and Kafka streams), with canonical transformation, sensitive data masking, and platform-specific output formatting.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)
![Kafka](https://img.shields.io/badge/Kafka-Enabled-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## 📋 Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [API Documentation](#api-documentation)
- [Configuration](#configuration)
- [Testing](#testing)
- [Docker Deployment](#docker-deployment)
- [Security](#security)
- [Performance](#performance)

## ✨ Features

### Core Functionality
- ✅ **Multi-Source Input**: Accept trades via REST API (CSV/JSON files) or Kafka messages
- ✅ **Canonical Transformation**: Normalize all trade data to a standard internal format
- ✅ **Data Masking**: Secure handling of sensitive fields (account numbers, PII)
- ✅ **Platform Output**: Convert to accounting platform-specific JSON format
- ✅ **Kafka Integration**: Asynchronous publishing to outbound topics
- ✅ **In-Memory Storage**: Fast temporary storage with TTL-based cleanup
- ✅ **Comprehensive Validation**: Input sanitization and format validation

### Technical Features
- 🔐 **Security Best Practices**: Input validation, data masking, secure deserialization
- ⚡ **High Performance**: Stream-based processing, async operations, efficient storage
- 📊 **Observability**: Spring Actuator metrics, structured logging
- 📚 **API Documentation**: Swagger/OpenAPI interactive documentation
- 🐳 **Containerization**: Docker and Docker Compose support
- ✅ **Test Coverage**: Unit tests, integration tests, Mockito mocks
- 🎯 **Spring Profiles**: Environment-specific configurations (dev/prod)

## 🏗️ Architecture
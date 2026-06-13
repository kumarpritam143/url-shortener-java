# URL Shortener API

A production-ready URL Shortener built using Core Java HttpServer.

## Features

* Generate short URLs
* HTTP 302 Redirection
* REST API
* Health Check Endpoint
* CORS Support
* ConcurrentHashMap Storage

## API Endpoints

### Health Check

GET

/health

Response:

{
"status":"UP"
}

### Create Short URL

GET

/shorten?url=https://www.google.com

Response:

{
"success": true,
"shortCode": "abc123",
"shortUrl": "http://localhost:9090/abc123"
}

### Redirect

GET

/{shortCode}

Example:

/abc123

Redirects to the original URL.

## Run Locally

Compile:

javac URLShortenerServer.java

Run:

java URLShortenerServer

Server:

http://localhost:9090

## Tech Stack

* Java
* HttpServer
* REST API
* ConcurrentHashMap
* HTTP 302 Redirect

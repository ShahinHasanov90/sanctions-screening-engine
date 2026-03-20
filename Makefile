.PHONY: build test run clean docker-build docker-run

build:
	mvn clean package -DskipTests

test:
	mvn test

run:
	mvn spring-boot:run

clean:
	mvn clean

docker-build:
	docker build -t sanctions-screening-engine .

docker-run:
	docker run -p 8080:8080 sanctions-screening-engine

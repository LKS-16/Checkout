#!/bin/bash
set -e
cd "$(git rev-parse --show-toplevel)"
[ -d Checkout/promocoes/src ] || { echo "Não achei Checkout/promocoes/src. Rode dentro do repositório da branch cupons."; exit 1; }

OLD=Checkout/promocoes/src
BASE=com.delivery.promocoesdelivery
P=promocoes/src/main/java/com/delivery/promocoesdelivery
T=promocoes/src/test/java/com/delivery/promocoesdelivery
mkdir -p $P/entity $P/repository $P/service $P/controller $P/dto $P/exception/handler \
         promocoes/src/main/resources $T promocoes/src/test/resources

# 1) mover os arquivos
git mv $OLD/main/promocoes/Cupom.java                 $P/entity/Cupom.java
git mv $OLD/main/promocoes/tipoDesconto.java          $P/entity/TipoDesconto.java
git mv $OLD/main/promocoes/CupomRepository.java       $P/repository/CupomRepository.java
git mv $OLD/main/promocoes/CupomService.java          $P/service/CupomService.java
git mv $OLD/main/promocoes/CupomController.java       $P/controller/CupomController.java
git mv $OLD/main/promocoes/Dtos.java                  $P/dto/Dtos.java
git mv $OLD/main/promocoes/PromocoesApplication.java  $P/PromocoesDeliveryApplication.java
git mv $OLD/main/promocoes/resources/application.properties promocoes/src/main/resources/application.properties
git mv $OLD/test/java/CumpomApiTest.java              $T/CupomApiTest.java
git mv $OLD/test/resources/application-test.properties promocoes/src/test/resources/application-test.properties
git mv Checkout/comum/src/NegocioException.java       $P/exception/NegocioException.java
git mv Checkout/comum/src/ErroResponse.java           $P/dto/ErroResponse.java
git mv Checkout/comum/src/GlobalExceptionHandler.java $P/exception/handler/GlobalExceptionHandler.java
git mv Checkout/lombok.config   promocoes/lombok.config
git mv Checkout/.gitignore      promocoes/.gitignore
git mv Checkout/.dockerignore   promocoes/.dockerignore
git mv Checkout/docker-compose.yml docker-compose.yml
git rm -q -r Checkout 2>/dev/null || true
rm -rf Checkout

# 2) package e imports
fix() { f=$1; pkg=$2; shift 2; imp=""
        for i in "$@"; do imp="$imp\nimport $BASE.$i;"; done
        sed -i "1s|.*|package $pkg;\n$imp|" "$f"; }
fix $P/entity/Cupom.java                  $BASE.entity
fix $P/entity/TipoDesconto.java           $BASE.entity
fix $P/repository/CupomRepository.java    $BASE.repository entity.Cupom
fix $P/service/CupomService.java          $BASE.service entity.Cupom entity.TipoDesconto repository.CupomRepository exception.NegocioException
fix $P/controller/CupomController.java    $BASE.controller service.CupomService
fix $P/dto/Dtos.java                      $BASE.dto entity.Cupom entity.TipoDesconto
fix $P/dto/ErroResponse.java              $BASE.dto
fix $P/exception/NegocioException.java    $BASE.exception
fix $P/exception/handler/GlobalExceptionHandler.java $BASE.exception.handler dto.ErroResponse exception.NegocioException
fix $P/PromocoesDeliveryApplication.java  $BASE
fix $T/CupomApiTest.java                  $BASE

sed -i -e '/^import br\.edu\.delivery\.comum\./d' \
       -e "s/br\.edu\.delivery\.promocoes\.Dtos/$BASE.dto.Dtos/" \
       $P/service/CupomService.java $P/controller/CupomController.java
sed -i -e 's/PromocoesApplication/PromocoesDeliveryApplication/g' \
       -e 's/(scanBasePackages = "br.edu.delivery")//' $P/PromocoesDeliveryApplication.java

# 3) configuração (porta 8007, igual ao README do time)
sed -i -e '/integracao\.auth/d' -e 's/^server.port=.*/server.port=8007/' promocoes/src/main/resources/application.properties
sed -i -e '/^x-host/d' -e '/extra_hosts/d' -e '/<<: \*host/d' -e '/AUTH_/d' \
       -e 's|build: {context: ., dockerfile: promocoes/Dockerfile}|build: ./promocoes|' \
       -e 's/8009/8007/g' docker-compose.yml

# 4) pom próprio e Dockerfile
cat > promocoes/pom.xml <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.5</version>
    <relativePath/>
  </parent>
  <groupId>com.delivery</groupId>
  <artifactId>promocoes</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <properties>
    <java.version>17</java.version>
  </properties>
  <dependencies>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
    <dependency><groupId>org.springdoc</groupId><artifactId>springdoc-openapi-starter-webmvc-ui</artifactId><version>2.6.0</version></dependency>
    <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
    <dependency><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><optional>true</optional></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
    <dependency><groupId>com.h2database</groupId><artifactId>h2</artifactId><scope>test</scope></dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId></plugin>
      <plugin>
        <groupId>org.jacoco</groupId>
        <artifactId>jacoco-maven-plugin</artifactId>
        <version>0.8.12</version>
        <configuration>
          <excludes><exclude>**/*Application.class</exclude></excludes>
        </configuration>
        <executions>
          <execution><goals><goal>prepare-agent</goal></goals></execution>
          <execution><id>report</id><phase>verify</phase><goals><goal>report</goal></goals></execution>
          <execution>
            <id>check</id><phase>verify</phase><goals><goal>check</goal></goals>
            <configuration>
              <rules><rule>
                <element>BUNDLE</element>
                <limits><limit><counter>LINE</counter><value>COVEREDRATIO</value><minimum>0.75</minimum></limit></limits>
              </rule></rules>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>
EOF

cat > promocoes/Dockerfile <<'EOF'
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8007
ENTRYPOINT ["java", "-jar", "app.jar"]
EOF

git add -A
echo "Pronto! Confira com 'git status' e faça o commit."
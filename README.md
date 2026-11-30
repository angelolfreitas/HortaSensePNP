# HortaSense Backend (MQTT e autenticação)

API de medições com login (JWT) e recebimento por MQTT. Java 21, Spring Boot 4.1.1, Maven, MySQL 8.

**Estado:** o código Java ainda não foi compilado nem executado. O esquema é provisório.

## Rodar localmente
Requer JDK 21, Maven e MySQL 8.

No cliente MySQL, como administrador (uma única vez):

    CREATE DATABASE hortasense CHARACTER SET utf8mb4;
    CREATE USER 'hortasense'@'localhost' IDENTIFIED BY 'hortasense';
    GRANT ALL PRIVILEGES ON hortasense.* TO 'hortasense'@'localhost';

A senha acima serve somente para desenvolvimento local. Depois:

    mvn spring-boot:run

O banco começa vazio. Leitura de teste (no cliente MySQL):

    USE hortasense;
    insert into medicoes (device, air_temperature_c, air_humidity_pct, soil_temperature_c, soil_moisture_pct, soil_adc, irrigation_status, uptime_ms) values ('hortasense_01', 24, 40, 22, 60, 1897, 'UMIDADE_ADEQUADA', 85760);

## Endpoints
- `GET /api/medicoes/ultimas?limite=10` (1 a 1000, mais recentes primeiro)
- `GET /api/medicoes?inicio=2026-11-29T00:00:00-03:00&fim=2026-11-30T00:00:00-03:00&pagina=0&tamanho=500`
  Retorna `itens`, `pagina`, `tamanho` e `tem_proxima`.
  Se usar fuso com `+`, codifique como `%2B`.

## Atenção
- O Supabase original usa PostgreSQL; esta versão é só para MySQL.
- Não exponha na internet: falta HTTPS e limite de tentativas de login.
- O broker MQTT padrão é público; use somente para testes.


## Variáveis obrigatórias
- `JWT_SECRET`: texto aleatório com 32 caracteres ou mais.
- `ADMIN_EMAIL` e `ADMIN_PASSWORD`: só na primeira execução (senha com 8+ caracteres).

## Autenticação
- `POST /api/auth/login` `{"email": "...", "senha": "..."}`
- `POST /api/auth/refresh` e `POST /api/auth/logout` `{"refresh_token": "..."}`
- `GET /api/medicoes/**`: exige `user::read`
- `POST /api/usuarios`: exige `admin::write`; corpo com `nome`, `email`, `senha`, `role`

Access token: 15 min. Refresh token: 7 dias, uso único. O logout revoga o refresh token;
o access token vale até expirar.

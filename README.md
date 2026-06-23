# Clock Logger

Aplicação Java simples que registra a hora atual a cada segundo e expõe um servidor HTTP na porta **8080**.

## Funcionalidades

- **Thread em background** — escreve a hora atual (`yyyy-MM-dd HH:mm:ss`) no arquivo `app.log` a cada 1 segundo. As entradas mais recentes ficam sempre no topo do arquivo.
- **`GET /now`** — retorna a hora atual
- **`GET /log`** — retorna as 20 entradas mais recentes do log

## Como executar

```bash
# Compilar
javac -d out src/App.java

# Executar
java -cp out App

# Testar (em outro terminal)
curl http://localhost:8080/now
curl http://localhost:8080/log
```

O arquivo `app.log` é gerado no diretório raiz do projeto.

## Monitoramento

```bash
# Atualiza o endpoint /log a cada 1 segundo
watch -n 1 curl -s http://localhost:8080/log

# Atualiza o arquivo de log a cada 1 segundo
watch -n 1 cat app.log
```

Pressione `Ctrl+C` para sair do `watch`.

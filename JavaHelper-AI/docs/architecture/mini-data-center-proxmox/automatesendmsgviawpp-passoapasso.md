
# Configuração para projeto automatesendmsgviawpp

## Objetivo
Preparar a VM vm-ubuntu-workstation para atuar como ambiente de integração e desenvolvimento do projeto automatesendmsgviawpp, reproduzindo uma arquitetura semelhante à utilizada na vm-app, porém consumindo o código-fonte diretamente a partir do PC Windows via compartilhamento SMB.

## Resuno do planejamento
Arquitetura Alvo
Produção
GitHub
   ↓
vm-app
   ↓
Docker Compose
   ↓
automatesendmsgviawpp

Desenvolvimento
PC Windows
   ↓
SMB
   ↓
vm-ubuntu-workstation
   ↓
Docker Compose
   ↓
automatesendmsgviawpp

Ambiente
VM
Nome: vm-ubuntu-workstation
IP: 192.168.0.25
Sistema: Ubuntu 24.04.4 LTS
Usuário: golbery

Compartilhar a pasta Windows via SMB.


PC Windows 
        ↓
Compartilhamento SMB
        ↓
vm-ubuntu-workstation
        ↓
Docker Compose
        ↓
automatesendmsgviawpp


Isso traz algumas vantagens importantes:

Você continua editando localmente no Windows.
A workstation passa a ser um ambiente de integração Linux.
O Docker fica isolado da sua máquina Windows.
A vm-app continua recebendo atualizações exclusivamente via GitHub, preservando a disciplina de deploy.

## 🗺️ Roteiro Geral das Etapas para produção

1. **Passo 1:** Subir o container Docker do **Selenium Chrome com noVNC** na `vm-app` e validar o acesso no navegador do seu PC.
2. **Passo 2:** Ajustar o código do repositório local [automatesendmsgviawpp](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp) (adaptar para `Remote WebDriver`, adicionar `requirements.txt` e persistência) e enviar para o GitHub (`git push`).
3. **Passo 3:** Conectar na `vm-app`, clonar o repositório (`git clone`) e preparar o ambiente virtual Python (`venv`).
4. **Passo 4:** Executar o script na `vm-app`, visualizar o WhatsApp Web pelo noVNC no navegador do PC, autenticar o QR Code e validar o envio.

---

### 🚀 Passo 1: Subir o Selenium Standalone Chrome no Servidor (`vm-app`)

O container do Selenium já traz o Google Chrome, ChromeDriver, servidor VNC e o **noVNC** (acesso web) pré-configurados.

#### 1.1. Conectar via SSH na `vm-app`
No terminal do seu PC, acesse o servidor de aplicações:
```bash
ssh golbery@192.168.0.12
```

---

#### 1.2. Criar a pasta de persistência e iniciar o container
No terminal da `vm-app`, execute:

```bash
mkdir -p ~/selenium-chrome-profile

docker run -d --name selenium-chrome \
  --restart always \
  -p 4444:4444 \
  -p 7900:7900 \
  --shm-size="2g" \
  -v ~/selenium-chrome-profile:/home/seluser/.config/google-chrome \
  selenium/standalone-chrome:latest
```

> **Por que esses parâmetros?**
> * `-p 4444:4444`: Porta onde o script Python enviará os comandos do Selenium.
> * `-p 7900:7900`: Porta da interface gráfica noVNC (para visualizar o navegador pelo seu browser).
> * `--shm-size="2g"`: Evita travamentos de memória compartilhada do Chrome.
> * `-v ~/selenium-chrome-profile:...`: Salva o perfil do Chrome no disco do servidor, garantindo que o login do WhatsApp permaneça salvo.

---

#### 1.3. Validar a execução
1. No terminal da `vm-app`, verifique se o container está `Up`:
   ```bash
   docker ps
   ```
2. No navegador do seu computador físico, acesse:
   **`http://192.168.0.12:7900`**
3. Clique em **Connect** e digite a senha padrão: `secret`.
4. Uma tela com uma área de trabalho limpa deverá aparecer na janela do navegador.

✅ **Status:** Concluído com sucesso! Interface noVNC acessível e pronta.

---

####  1.4. Troubleshooting Registrado: Erro de Disco Cheio (`no space left on device`)
* **Problema:** Durante o download da imagem `selenium/standalone-chrome:latest`, o Docker retornou o erro `write ... no space left on device`.
* **Causa:** O instalador do Ubuntu Server alocou inicialmente apenas 9,8 GB para o volume raiz `/dev/mapper/ubuntu--vg-ubuntu--lv`, apesar de o disco no Proxmox possuir 20 GB alocados.
* **Solução aplicada (On-line sem reinicialização):**
  1. Limpeza de containers e imagens paradas:
     ```bash
     docker container prune -f
     docker image prune -a -f
     sudo apt clean && sudo apt autoremove -y
     sudo journalctl --vacuum-size=100M
     ```
  2. Expansão do volume lógico e sistema de arquivos LVM:
     ```bash
     sudo lvextend -l +100%FREE /dev/mapper/ubuntu--vg-ubuntu--lv
     sudo resize2fs /dev/mapper/ubuntu--vg-ubuntu--lv
     ```
  3. Resultado: Espaço expandido com sucesso de **9,8 GB** para **17,32 GB**, liberando espaço suficiente para baixar a imagem e subir o container.

---

### 💻 Passo 2: Adaptação e Versionamento do Código Local

1. Criado o arquivo [requirements.txt](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/requirements.txt) (`selenium>=4.20.0`).
2. Atualizado o script [msgwpp.py](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/msgwpp.py) com suporte a WebDriver Remoto, sanitização de números e resiliência de seletores.
3. Criado o arquivo [.dockerignore](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/.dockerignore) e o [Dockerfile](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/Dockerfile) baseado em `python:3.12-slim`.
4. Criado o arquivo [docker-compose.yml](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/docker-compose.yml) orquestrando o `selenium-chrome` e o `wpp-app` na mesma rede Docker (`wpp-network`).
5. Realizado commit (`d168792`) e push para o repositório remoto (`origin/main`).

✅ **Status:** Concluído com sucesso!

---

### 🚀 Passo 3: Deploy e Construção da Imagem Docker na `vm-app`

Agora o servidor de aplicações rodará 100% conteinerizado via Docker Compose, sem precisar instalar pacotes Python no sistema operacional:

#### 3.1. Clonar o repositório atualizado:
No terminal da `vm-app` (`ssh devops@192.168.0.12`):
```bash
git clone https://github.com/golberysantos/automatesendmsgviawpp.git
cd automatesendmsgviawpp
```

#### 3.2. Migrar o Selenium para a rede gerenciada do Compose:
Como já subimos o container no Passo 1, vamos substituí-lo para integrar na rede do Compose:
```bash
docker stop selenium-chrome && docker rm selenium-chrome
docker compose up -d selenium-chrome
```
*(O volume de persistência `~/selenium-chrome-profile` continua intacto)*.

#### 3.3. Construir a imagem da aplicação Python:
```bash
docker compose build
```

✅ **Status:** Concluído com sucesso! Imagem `automatesendmsgviawpp-wpp-app:latest` construída em 16s.

---

### 📱 Passo 4: Autenticação e Execução

#### 4.1. Abrir o noVNC no navegador do PC
Acesse: **`http://192.168.0.12:7900`** (senha: `secret`).
*(Mantenha essa aba aberta ao lado do seu terminal)*.

#### 4.2. Iniciar a automação em modo interativo
No terminal da `vm-app` (`~/automatesendmsgviawpp`):
```bash
git pull
docker compose build
docker compose run --rm wpp-app
```

#### 4.3. Novo Fluxo de Arquitetura & UX:
1. **Entrada de Contatos:** O script lê o arquivo [contatos.csv](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/data/contatos.csv) montado via volume `./data:/app/data`.
2. **Mensagem Externa Desacoplada & Fail-Safe:** O texto do disparo fica no arquivo [mensagem.txt](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/data/mensagem.txt).
   * Pode ser editado livremente sem tocar no código Python.
   * Suporta a tag `{nome}` para personalização dinâmica.
   * Exibe preview no terminal antes do envio.
   * **Política Fail-Safe:** Sem mensagem chumbada no código; se o arquivo não existir ou estiver vazio, a automação aborta a execução para evitar envios acidentais (*Silent Fallback Hazard*).
3. **Envio via URL Direta (Padrão Ouro):** 
   - A automação navega diretamente para `https://web.whatsapp.com/send?phone=...&text=...`.
   - Abre o chat instantaneamente com a mensagem pré-carregada e clica em Enviar.
   - Detecta números inexistentes/sem WhatsApp através do popup de erro nativo.
4. **Persistência em Tempo Real:** 
   - Conforme cada número é processado, o status no CSV é atualizado (`ENVIADO`, `INVALIDO`) com data e hora.
   - Se a execução for interrompida e reiniciada, ela pula quem já foi processado e continua apenas os `PENDENTES`.
5. **Intervalo Anti-Bloqueio:** Pausa randômica de 6 a 12 segundos entre disparos para segurança da conta.

---

#### 4.4. Troubleshooting Registrado: Permissões de Volume e Kernel 6.8 (Ubuntu 24.04)
* **Sintoma:** Erro `SessionNotCreatedException: session not created: Chrome instance exited` e mensagem `chrome_crashpad_handler: --database is required`.
* **Causas e Soluções aplicadas:**
  1. **Seccomp / Syscalls do Kernel 6.8:** O Ubuntu 24.04 bloqueia chamadas de sistema não privilegiadas do Chrome por padrão.  
     *Solução:* Adicionado `security_opt: [seccomp:unconfined]` no serviço `selenium-chrome` do [docker-compose.yml](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/docker-compose.yml).
  2. **Aceleração Gráfica em Ambiente Server:** Chrome tentava carregar hardware de GPU inexistente na VM.  
     *Solução:* Adicionado `--disable-gpu` nas opções do Chrome no [msgwpp.py](file:///d:/TOSHIBA320GB/wamp/www/gos/automatesendmsgviawpp/msgwpp.py).
  3. **Permissão do Volume Montado (`seluser` vs `root`):** O volume nomeado foi criado com permissões `root:root`, impedindo o usuário `seluser` (UID 1200) de gravar o perfil e o Crashpad do Chrome.  
     *Solução:* Ajustado o dono da pasta com:
     ```bash
     docker exec -u 0 selenium-chrome chown -R seluser:seluser /home/seluser
     ```
* **Resultado:** Chrome inicializou com sucesso e a aplicação conectou no Selenium Grid.


---
docker-compose.yml
```  
version: '3.8'

services:
  selenium-chrome:
    image: selenium/standalone-chrome:latest
    container_name: selenium-chrome
    restart: always
    ports:
      - "4444:4444"
      - "7900:7900"
    shm_size: "2g"
    volumes:
      - ~/selenium-chrome-profile:/home/seluser/.config/google-chrome
    security_opt:
      - seccomp:unconfined
    environment:
      - SE_EVENT_BUS_HOST=[IP_ADDRESS]
      - SE_EVENT_BUS_PORT=4442

  wpp-app:
    build: .
    container_name: wpp-app
    restart: on-failure
    depends_on:
      - selenium-chrome
    environment:
      - SELENIUM_REMOTE_URL=http://selenium-chrome:4444/wd/hub
      - CHROME_OPTIONS=--no-sandbox --disable-dev-shm-usage
    volumes:
      - ./data:/app/data
    networks:
      - wpp-network

volumes:
  selenium-chrome-profile:
    driver: local

networks:
  wpp-network:
    driver: bridge

```
---




## 🗺️ Roteiro Geral das Etapas para desenvolvimento

### ✅ FASE 1 - Preparação da Workstation
Objetivo

Transformar a vm-ubuntu-workstation em uma máquina de desenvolvimento Docker.

Checklist
 Atualizar Ubuntu
 Instalar Docker Engine
 Instalar Docker Compose Plugin
 Adicionar seu usuário ao grupo docker
 Validar docker run hello-world
 Validar docker compose version

Resultado esperado:
docker ps
docker compose version
funcionando sem sudo.

Ver ANEXO FASE 1.

### ✅ FASE 2 - Compartilhar Projeto Windows via SMB
Objetivo

Expor:

D:\TOSHIBA320GB\wamp\www\gos\automatesendmsgviawpp


como compartilhamento de rede.

Checklist
 Criar compartilhamento SMB no Windows
 Criar usuário de acesso (ou usar usuário existente)
 Testar acesso a partir da workstation
 Mapear compartilhamento em /mnt/devcode
 Configurar montagem persistente em /etc/fstab

Resultado esperado:

ls /mnt/devcode


exibir os arquivos do projeto.

### ✅ FASE 3 - Preparar Ambiente Docker
Objetivo

Executar o projeto diretamente a partir do compartilhamento SMB.

Checklist
 Clonar apenas arquivos auxiliares se necessário
 Ajustar docker-compose.yml para bind mount
 Validar build
 Validar acesso a data/
 Testar reinício dos containers

Resultado esperado:

docker compose up


subindo a aplicação usando arquivos do Windows.

### ✅ FASE 4 - Fluxo de Desenvolvimento
Objetivo

Estabelecer fluxo oficial de trabalho.

Fluxo final
VS Code
     ↓
Editar arquivos
     ↓
SMB
     ↓
Workstation Docker
     ↓
Testes
     ↓
Git Commit
     ↓
GitHub
     ↓
vm-app

Checklist
 Teste de alteração em tempo real
 Git funcionando
 Build reproduzível
 Documentação atualizada
### ✅ FASE 5 - Melhorias Futuras (Opcional)

Depois podemos evoluir para:

Portainer
GitHub Actions
Registro privado de imagens
Ambiente dev/staging/prod
VS Code Remote Containers
Traefik/Nginx Reverse Proxy



## ANEXO FASE 1.

Fase 01 - Preparação da vm-ubuntu-workstation para Ambiente Docker

**Data da validação final:** 02/11/2026 (após reboot)

### Ambiente

```bash
cat /etc/os-release
whoami
```

Ubuntu 24.04.4 LTS (Noble Numbat), usuário `golbery`.

### Instalação do Docker

Atualização, dependências (`ca-certificates curl gnupg lsb-release`), chave GPG em `/etc/apt/keyrings/docker.gpg`, repositório oficial `docker.list`, instalação de `docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin` e `sudo usermod -aG docker golbery` (reconectar o SSH). Os comandos são os do roteiro original.

> **Segurança:** o grupo `docker` equivale a acesso root na VM. O usuário `golbery` é o mesmo do bastion e dos túneis até o banco.

### Problemas encontrados e correções

**1. Podman interceptando o comando `docker`.** O `docker version` mostrava "Emulate Docker CLI using podman". Os pacotes `podman` e `podman-docker` foram removidos com `apt remove`. Resta o estado `rc` (configurações residuais), e o `apt purge -y podman` é opcional. A verificação correta é `dpkg -l | grep '^ii.*podman' || echo "sem podman"`.

**2. `docker.list` vazio.** O `apt policy docker-ce` retornava `Candidate: (none)`. O arquivo foi recriado com o codename `noble` fixo, e o candidato passou a ser `5:29.9.2`.

**3. `TLS handshake timeout` no `docker pull`.**

*Hipótese inicial (MTU): não confirmada.* O MTU da `ens18` era 1400 e foi reduzido a 1350. Os testes `ping -M do -s 1472` e `-s 1400` falharam por limite local da interface (mensagem "message too long"), não por limite do caminho. Só o `-s 1300` foi informativo. O ajuste de MTU **não resolveu** o sintoma.

*Causa provável: IPv6 até o registry (hipótese forte, não prova formal).*

| Evidência | Resultado |
|---|---|
| `curl -4` ao registry, 10 tentativas | 401 em ~0,5 s, 8 IPs diferentes |
| `curl` sem `-4` | Escolheu IPv6 (`2600:1f18:...`) e estourou 15 s |
| `docker pull hello-world` ×4 | Todos `TLS handshake timeout` |
| Após `sysctl net.ipv6.conf.ens18.disable_ipv6=1` | `hello-world`, `alpine` e `busybox` baixados sem erro |
| Após o reboot | IPv6 permanece desabilitado e o pull segue funcionando |

O sucesso registrado anteriormente para o `hello-world` não se reproduziu nesta sessão. O endereço IPv6 da VM é dinâmico (SLAAC, com rota anunciada pelo roteador e expiração), o que é compatível com comportamento intermitente, mas isso é uma suposição. **Não testado:** religar o IPv6 e ver o erro voltar, e a comparação de MTU em IPv6 (o teste controlado foi invalidado porque o IPv6 já estava desligado). O roteador anuncia `mtu 1492` na rota padrão IPv6, e o mecanismo exato da falha não foi determinado.

### Configurações aplicadas (persistentes)

| Arquivo | Conteúdo / finalidade |
|---|---|
| `/etc/netplan/50-cloud-init.yaml` | `ens18` com `mtu: 1350`; `ens19` sem MTU explícito (1500) |
| `/etc/cloud/cloud.cfg.d/99-disable-network-config.cfg` | `network: {config: disabled}`. O `90-installer-network.cfg` está desatualizado (sem `mtu` e sem a `ens19`) e sobrescreveria a rede se o cloud-init a regenerasse |
| `/etc/docker/daemon.json` | `"mtu": 1350`, `"log-driver": "local"`, `max-size 10m`, `max-file 3` |
| `/etc/sysctl.d/99-ipv6-ens18.conf` | `net.ipv6.conf.ens18.disable_ipv6 = 1` |

O IPv6 foi desligado só na `ens18`, preservando o loopback. O ambiente é IPv4 por desenho. Isso **contorna** o sintoma na VM e não corrige a rede que anuncia IPv6 com problema.

**Decisão:** o MTU 1350 foi mantido **por precaução**, não como correção comprovada. O IPv4 passa nele normalmente e os 50 bytes não pesam.

### Validação final (após reboot em 02/11/2026 22:09 UTC)

| Verificação | Resultado |
|---|---|
| `ens18` | MTU 1350 persistente |
| IPv6 em `ens18` | `disable_ipv6 = 1`, sem endereço global |
| `docker version` | Client/Server Docker Engine Community 29.9.2 |
| `docker info` | `Server=29.9.2 Logging=local` |
| `systemctl is-enabled docker containerd` | `enabled` `enabled` |
| `docker run --rm hello-world` | "Hello from Docker!" |
| `docker run --rm alpine ip link show eth0` | MTU 1350 (default bridge) |
| `docker pull busybox` (pós-reboot) | Sucesso |
| `docker compose version` | v5.6.1 |
| `id` | Usuário no grupo `docker` |
| Rede interna | `ens19` UP com `192.168.100.25/24` |

**Versões:** Docker Engine 29.9.2 (API 1.56), containerd 2.4.2, runc 1.5.2, Compose 5.6.1.

### Pendências fora do escopo da Fase 1

- **PostgreSQL da vm-db recusa conexão em `192.168.100.20:5432`** (`Connection refused`, ou seja, o host responde). O teste de isolamento passou: o PC recebeu timeout ao tentar alcançar a rede interna direto. Pendente: controle de portas 22/5432 e diagnóstico na vm-db. Não bloqueia o `automatesendmsgviawpp`, que usa CSV.
- **vm-app:** verificar IPv6 global e `curl -6` ao registry (o deploy depende de `git pull` e `docker pull`).
- **Rede do Compose (Fase 3):** definir e validar o MTU na rede `wpp-network` e confirmar que a saída é por IPv4.
- **IP do PC:** o `SourceAddress` observado foi `192.168.0.29`, e a documentação diz `192.168.0.34`. Conferir na Fase 2 (SMB).
- **Documentação:** atualizar o `mini-datacenter-documentation.md` (MTU 1350 e IPv6 desligado na `ens18` da workstation).

### Estado final da Fase 1

✅ **Concluída.** A workstation está pronta como host Docker (Engine, Compose, MTU persistente, logs com rotação e pull funcionando após reboot).

### Próxima fase

Fase 2: integração do código-fonte do Windows com a workstation via SMB/CIFS (`/mnt/devcode`).



---
## ANEXO FASE 2.
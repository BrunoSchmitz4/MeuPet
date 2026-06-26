# MeuPet

Aplicativo Android para resgate e adoção de animais. Permite publicar pets perdidos, encontrados ou para adoção, gerenciar vacinas, favoritar publicações e visualizar pets em um mapa interativo.

---

## Sumário

- [Pré-requisitos](#pré-requisitos)
- [Como rodar o projeto](#como-rodar-o-projeto)
- [Firebase](#firebase)
- [Google Maps e Geocoding API](#google-maps-e-geocoding-api)
- [Login com Google](#login-com-google)
- [Câmera e Galeria](#câmera-e-galeria)
- [Localização GPS](#localização-gps)
- [Banco de Dados Local — Room/SQLite](#banco-de-dados-local--roomsqlite)
- [Arquitetura](#arquitetura)
- [Estrutura de Pacotes](#estrutura-de-pacotes)
- [Casos de Uso](#casos-de-uso)
- [Telas e Funcionalidades](#telas-e-funcionalidades)
- [Tecnologias](#tecnologias)

---

## Pré-requisitos

- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 17 (incluso no Android Studio)
- Android SDK com API Level 34 instalado
- Dispositivo ou emulador com Android 7.0+ (minSdk 24)
- Conta Google para configurar Firebase e Google Cloud

---

## Como rodar o projeto

### 1. Clonar o repositório

```bash
git clone https://github.com/DaiiOliveira/MeuPet.git
cd MeuPet
```

### 2. Configurar `local.properties`

Na raiz do projeto, edite o arquivo `local.properties`:

```properties
sdk.dir=C\:\\Users\\SEU_USUARIO\\AppData\\Local\\Android\\Sdk
MAPS_API_KEY=SUA_CHAVE_DO_MAPS_AQUI
```

No macOS/Linux o caminho seria: `sdk.dir=/Users/SEU_USUARIO/Library/Android/sdk`

### 3. Adicionar `google-services.json`

Baixe o arquivo `google-services.json` do Firebase Console e coloque dentro de `app/`. Veja a seção [Firebase](#firebase) para instruções completas.

### 4. Configurar o Web Client ID

Em `app/src/main/res/values/strings.xml`, substitua o valor de `default_web_client_id` pelo Web Client ID do seu projeto Firebase. Veja a seção [Login com Google](#login-com-google) para mais detalhes.

### 5. Abrir no Android Studio

1. Abra o Android Studio e clique em **Open**
2. Selecione a pasta raiz do projeto
3. Aguarde o Gradle sincronizar (pode levar alguns minutos na primeira vez)
4. Conecte um dispositivo Android via USB com **Depuração USB ativada**, ou crie um **Emulador AVD** com API 24+
5. Clique em **Run ▶** (Shift+F10)

---

## Firebase

O app usa três serviços do Firebase. Todos são configurados a partir do `google-services.json` colocado na pasta `app/`.

### Como configurar o projeto no Firebase

1. Acesse [console.firebase.google.com](https://console.firebase.google.com) e crie um projeto
2. Clique em **Adicionar app → Android**
3. Informe o package name: `com.meupet.app`
4. Baixe o `google-services.json` e coloque em `app/`
5. Ative os três serviços descritos abaixo

---

### Firebase Authentication

Gerencia login e cadastro. Dois métodos são suportados:

- **E-mail e senha** — cadastro tradicional com nome, e-mail e senha
- **Google Sign-In** — login com conta Google (requer configuração adicional, veja seção [Login com Google](#login-com-google))

**Como ativar no Firebase Console:**
Authentication → Sign-in methods → Ativar "E-mail/senha" e "Google"

---

### Firebase Firestore

Banco de dados NoSQL na nuvem. O app usa duas coleções:

**Coleção `users`**

Criada automaticamente no primeiro login do usuário. Cada documento usa o UID do Firebase Auth como ID.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | String | UID do Firebase Auth |
| `name` | String | Nome do usuário |
| `email` | String | E-mail |
| `photoUrl` | String | URL da foto de perfil |
| `petsCount` | Int | Quantidade de pets resgatados |

No login com e-mail/senha, o documento é criado sem `photoUrl`. No login com Google, se o documento ainda não existir, é criado com a foto da conta Google. Se já existir, o `photoUrl` é atualizado automaticamente com a foto mais recente do Google.

**Coleção `pets`**

Cada documento representa uma publicação de pet.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | String | UUID gerado no app |
| `name` | String | Nome do pet |
| `breed` | String | Raça |
| `age` | String | Faixa de idade |
| `sex` | String | Sexo |
| `size` | String | Tamanho |
| `description` | String | Descrição e características |
| `photoUrl` | String | URL da foto (Firebase Storage) |
| `status` | String | `ADOPTION`, `LOST` ou `FOUND` |
| `latitude` | Double | Coordenada geográfica |
| `longitude` | Double | Coordenada geográfica |
| `locationName` | String | Endereço digitado pelo usuário |
| `contactPhone` | String | Telefone de contato (opcional) |
| `ownerId` | String | UID do dono da publicação |
| `ownerName` | String | Nome do dono |
| `ownerPhotoUrl` | String | Foto do dono |
| `createdAt` | Long | Timestamp de criação (milissegundos) |

**Como criar o banco no Firebase Console:**
Firestore Database → Criar banco → Iniciar no modo de teste

---

### Firebase Storage

Armazena as fotos enviadas pelo usuário. Dois caminhos são usados:

- `pets/{petId}.jpg` — foto do pet ao publicar ou editar uma publicação
- `users/{uid}.jpg` — nova foto de perfil ao editar o perfil

O fluxo é: o app faz upload do arquivo para o Storage, obtém a URL de download e salva essa URL no documento correspondente do Firestore.

**Como ativar no Firebase Console:**
Storage → Começar → Aceitar as regras padrão

---

## Google Maps e Geocoding API

O app usa dois serviços distintos do Google para funcionalidades de localização. Ambos usam a mesma chave de API definida no `local.properties`.

### Google Maps SDK for Android

Renderiza o mapa interativo na tela de Mapa com marcadores de pets. A chave é injetada automaticamente no `AndroidManifest.xml` pelo Gradle durante o build, a partir do valor `MAPS_API_KEY` no `local.properties`.

**Como ativar:**
1. Acesse [Google Cloud Console](https://console.cloud.google.com)
2. Selecione o mesmo projeto do Firebase
3. APIs & Services → Library → busque **Maps SDK for Android** → Ativar

### Geocoding API (REST)

Converte o endereço digitado pelo usuário em coordenadas (latitude/longitude) ao cadastrar um pet. O app faz uma chamada HTTP direto para a API REST do Google — diferente do `Geocoder` nativo do Android, que não funciona em emuladores.

A mesma chave do Maps é usada, mas ela **não pode ter restrição de "Aplicativo Android"** para que chamadas REST funcionem. Use restrição de IP ou deixe sem restrição.

**Como ativar:**
1. APIs & Services → Library → busque **Geocoding API** → Ativar
2. Em Credentials, verifique que a chave permite essa API

---

## Login com Google

Para o login com Google funcionar, além de ativar o provedor no Firebase Authentication, é necessário registrar o **SHA-1 do certificado de assinatura** do app no Firebase.

### Obter o SHA-1 do debug keystore

**Windows:**
```bash
keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
```

**macOS/Linux:**
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Copie a linha que começa com `SHA1:`.

### Registrar o SHA-1 no Firebase

1. Firebase Console → Project Settings → Seus apps → App Android
2. Clique em **Adicionar impressão digital**
3. Cole o SHA-1 copiado e salve
4. Baixe o `google-services.json` atualizado e substitua em `app/`

Para builds de release, o SHA-1 do keystore de produção também precisa ser registrado.

### Configurar o Web Client ID

O login com Google exige um **Web Client ID** (não o Android Client ID). Ele fica em `app/src/main/res/values/strings.xml`:

```xml
<string name="default_web_client_id">SEU_WEB_CLIENT_ID.apps.googleusercontent.com</string>
```

Para encontrar esse ID:
- Firebase Console → Authentication → Sign-in methods → Google → Web SDK configuration → **Web client ID**
- Ou no `google-services.json`, procure o `client_id` com `"client_type": 3`

### OAuth Consent Screen

No Google Cloud Console → APIs & Services → OAuth consent screen:

- Se estiver em modo **"Testing"**: adicione o e-mail do usuário em **Test users**
- Se estiver em **"Em produção"**: qualquer conta Google pode fazer login sem restrição

---

## Câmera e Galeria

O app permite tirar fotos pela câmera ou escolher da galeria em dois fluxos:

- **Tela de cadastro** — foto de perfil do usuário (opcional)
- **Tela de cadastrar/editar pet** — foto do pet (obrigatória)

As permissões são declaradas no `AndroidManifest.xml` e solicitadas em tempo de execução:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

Fotos tiradas pela câmera são salvas em arquivo temporário no armazenamento interno do app e expostas para o sistema via **FileProvider**, configurado em `app/src/main/res/xml/file_paths.xml`. Isso é necessário a partir do Android 7.0 para compartilhar URIs de arquivo com outros apps (como o app de câmera do sistema).

---

## Localização GPS

Ao cadastrar um pet, o app tenta obter a localização atual do dispositivo via **FusedLocationProviderClient** para preencher automaticamente as coordenadas de latitude e longitude.

O usuário também pode digitar o endereço manualmente no campo de texto. Quando um endereço é digitado, ele tem prioridade sobre as coordenadas do GPS — o app o converte em coordenadas via Geocoding API REST (veja seção [Google Maps e Geocoding API](#google-maps-e-geocoding-api)).

Permissões necessárias (já declaradas no manifest e solicitadas em tempo de execução):

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

---

## Banco de Dados Local — Room/SQLite

O app usa **Room**, a biblioteca oficial do Android sobre SQLite, para persistência de dados no dispositivo. O banco se chama `meupet_database` e possui três tabelas independentes.

### Por que Room e não apenas Firestore?

- **Vacinas** são dados pessoais do dono do pet — não precisam estar na nuvem nem ser visíveis para outros usuários
- **Favoritos** são específicos de cada dispositivo — cada pessoa tem sua própria lista local
- **Cache de pets** permite que a tela de início mostre conteúdo mesmo sem conexão à internet

### Como o Room funciona

Room é uma camada de abstração sobre o SQLite nativo do Android. Ele elimina a necessidade de escrever queries SQL manualmente para operações comuns e integra nativamente com `LiveData` e coroutines do Kotlin.

Cada tabela é definida por uma **Entity** (data class anotada com `@Entity`) e acessada por um **DAO** (interface com as queries anotadas). O `AppDatabase` reúne tudo e fornece uma instância singleton do banco.

---

### Tabela `vaccines`

Armazena o histórico de vacinação de cada pet. As datas são salvas como `Long` (timestamp Unix em milissegundos).

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | String (PK) | UUID gerado ao adicionar a vacina |
| `petId` | String | ID do pet ao qual a vacina pertence |
| `name` | String | Nome da vacina (ex: Antirrábica) |
| `type` | String | Tipo (ex: Core Vaccine) |
| `appliedDate` | Long | Data de aplicação em timestamp |
| `nextDoseDate` | Long | Data da próxima dose em timestamp |

**Operações disponíveis (VaccineDao):**

| Operação | Descrição |
|---|---|
| `insert` | Adiciona uma vacina (substitui se ID repetido) |
| `update` | Atualiza os dados de uma vacina existente |
| `deleteById` | Remove uma vacina pelo ID |
| `getVaccinesByPetId` | Retorna todas as vacinas de um pet via `LiveData`, ordenadas por data de aplicação decrescente |

A tela de Vacinas calcula automaticamente, com base no `nextDoseDate`:
- **Em dia**: `nextDoseDate > System.currentTimeMillis()`
- **Atrasada**: `nextDoseDate <= System.currentTimeMillis()`

---

### Tabela `favorites`

Armazena os pets favoritados pelo usuário com uma cópia mínima dos dados para exibição offline.

| Coluna | Tipo | Descrição |
|---|---|---|
| `petId` | String (PK) | ID do pet no Firestore |
| `petName` | String | Nome do pet |
| `petPhotoUrl` | String | URL da foto do pet |
| `status` | String | Status da publicação |
| `userId` | String | UID do usuário dono do favorito |

**Operações disponíveis (FavoriteDao):**

| Operação | Descrição |
|---|---|
| `insert` | Adiciona um favorito |
| `deleteByPetId` | Remove um favorito pelo ID do pet |
| `getAllFavorites` | Retorna todos os favoritos do usuário via `LiveData`, ordem alfabética |
| `getAllFavoritesOnce` | Retorna a lista uma única vez (sem `LiveData`), usado para limpeza de órfãos |
| `isFavorite` | Verifica se um pet específico está favoritado |

**Limpeza automática de favoritos órfãos:**

Quando um pet é excluído do Firestore, o favorito correspondente é removido imediatamente do banco local. Além disso, ao abrir a tela de Favoritos, o app busca todos os pets existentes no Firestore, compara com a lista local e remove qualquer favorito cujo pet não exista mais. Se a busca remota falhar (sem internet), nada é removido para não apagar dados válidos.

---

### Tabela `cached_pets`

Cópia local das publicações vindas do Firestore. Contém todos os campos do modelo `Pet` para que a tela de início possa funcionar offline.

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | String (PK) | ID do pet |
| `name` | String | Nome |
| `breed` | String | Raça |
| `age` | String | Idade |
| `sex` | String | Sexo |
| `size` | String | Tamanho |
| `description` | String | Descrição |
| `photoUrl` | String | URL da foto |
| `status` | String | ADOPTION / LOST / FOUND |
| `latitude` | Double | Latitude |
| `longitude` | Double | Longitude |
| `locationName` | String | Endereço |
| `ownerId` | String | UID do dono |
| `ownerName` | String | Nome do dono |
| `ownerPhotoUrl` | String | Foto do dono |
| `createdAt` | Long | Timestamp de criação |

**Operações disponíveis (CachedPetDao):**

| Operação | Descrição |
|---|---|
| `insertAll` | Insere uma lista de pets (substitui se ID repetido) |
| `getAllCached` | Retorna todos os pets em cache via `LiveData`, ordem de criação decrescente |
| `clearCache` | Apaga todo o cache (chamado antes de inserir dados novos) |

**Como o cache funciona:**

A cada vez que o app busca pets do Firestore com sucesso, ele: (1) apaga todo o cache, (2) insere os dados novos. A tela observa o banco local via `LiveData`, então se a próxima abertura do app não tiver internet, os dados do cache são exibidos automaticamente.

---

### Fluxo completo de dados

```
┌──────────────────────────────────────────────────────┐
│                    FIREBASE (nuvem)                   │
│                                                       │
│  Firestore "users"     Firestore "pets"               │
│  (perfis)              (publicações)                  │
│                                                       │
│  Firebase Storage      Firebase Auth                  │
│  (fotos)               (login/cadastro)               │
└───────────────────────────┬──────────────────────────┘
                            │ fetch → cache local
                            ▼
┌──────────────────────────────────────────────────────┐
│              ROOM / SQLite (local, no dispositivo)    │
│                                                       │
│  vaccines               favorites      cached_pets    │
│  (apenas local,         (apenas        (espelho do    │
│  nunca vai p/ nuvem)    local)          Firestore)    │
└───────────────────────────┬──────────────────────────┘
                            │ LiveData
                            ▼
                       ViewModel
                            │ observe
                            ▼
                    Fragment / Activity
```

---

## Arquitetura

O app segue o padrão **MVVM (Model-View-ViewModel)** com os componentes da arquitetura do Android:

- **View** (Activities e Fragments) — observa `LiveData` dos ViewModels e atualiza a UI. Não contém lógica de negócio
- **ViewModel** — mantém o estado da tela, sobrevive a rotações de tela, chama os repositórios via coroutines
- **Repository** — única fonte de verdade dos dados; decide se busca do Firestore ou do Room e faz o cache
- **Model** — data classes (`User`, `Pet`, `Vaccine`) usadas em toda a aplicação; entidades Room (`VaccineEntity`, `FavoriteEntity`, `CachedPetEntity`) são exclusivas do banco local

A navegação entre telas é feita com **Navigation Component** e **Safe Args**, que geram código tipado para passar argumentos entre destinos (ex: passar o `petId` ao abrir o detalhe de um pet).

---

## Estrutura de Pacotes

```
com.meupet.app/
├── database/
│   ├── dao/            → VaccineDao, FavoriteDao, CachedPetDao
│   ├── entity/         → VaccineEntity, FavoriteEntity, CachedPetEntity
│   └── AppDatabase.kt  → instância singleton do banco Room
├── model/              → User, Pet, Vaccine, PetStatus
├── repository/         → UserRepository, PetRepository, VaccineRepository
├── ui/
│   ├── activity/       → SplashActivity, LoginActivity, RegisterActivity, MainActivity
│   ├── adapter/        → PetAdapter, VaccineAdapter, FavoriteAdapter, MyPetAdapter, MyPostAdapter
│   └── fragment/       → HomeFragment, MapFragment, AddPetFragment, ProfileFragment,
│                          VaccinesFragment, PetDetailFragment, FavoritesFragment, MyPostsFragment
├── util/               → GeocodingHelper, DateUtils, ImageUtils
├── viewmodel/          → AuthViewModel, HomeViewModel, MapViewModel, AddPetViewModel,
│                          ProfileViewModel, VaccinesViewModel, PetDetailViewModel,
│                          FavoritesViewModel, MyPostsViewModel
└── MeuPetApplication.kt → inicializa Firebase e o banco Room
```

---

## Casos de Uso

| # | Ator | Caso de uso | Descrição |
|---|---|---|---|
| 1 | Visitante | Criar conta | Usuário se registra com e-mail, senha e foto de perfil (câmera ou galeria) |
| 2 | Visitante | Fazer login | Usuário autentica com e-mail/senha ou conta Google |
| 3 | Usuário | Navegar pelo feed | Visualiza lista de pets com filtros: Adoção, Perdido ou Encontrado |
| 4 | Usuário | Ver detalhes de um pet | Acessa foto ampliada, informações completas e dados de contato do dono |
| 5 | Usuário | Favoritar um pet | Marca ou desmarca um pet como favorito |
| 6 | Usuário | Cadastrar pet | Publica um pet com nome, raça, idade, sexo, porte, foto e localização |
| 7 | Usuário | Reportar pet perdido | Cadastra um pet com status "Perdido" e última localização conhecida |
| 8 | Usuário | Reportar pet encontrado | Cadastra um pet com status "Encontrado" para conectar com o dono |
| 9 | Usuário | Visualizar pets no mapa | Explora marcadores no Google Maps com pets perdidos, encontrados e para adoção |
| 10 | Usuário | Filtrar pets no mapa | Filtra os marcadores por status |
| 11 | Usuário | Gerenciar carteira de vacinação | Adiciona, edita e remove vacinas dos seus pets |
| 12 | Usuário | Monitorar status das vacinas | Visualiza contagem de vacinas em dia e atrasadas |
| 13 | Usuário | Selecionar pet nas vacinas | Alterna entre seus pets para ver a carteira de cada um |
| 14 | Usuário | Ver perfil | Visualiza seus dados, foto e lista de pets cadastrados |
| 15 | Usuário | Editar perfil | Atualiza nome e foto de perfil |
| 16 | Usuário | Editar publicação | Atualiza dados de um pet publicado |
| 17 | Usuário | Excluir publicação | Remove um pet do Firestore e limpa favoritos locais relacionados |
| 18 | Usuário | Fazer logout | Encerra a sessão e retorna à tela de login |

---

## Telas e Funcionalidades

| Tela | Descrição |
|---|---|
| Splash | Verifica se há sessão ativa e redireciona para Login ou Home |
| Login | Autenticação via e-mail/senha ou Google |
| Cadastro | Registro com foto de perfil (câmera ou galeria) |
| Home (Feed) | Lista de pets com filtros por status e pull-to-refresh |
| Mapa | Google Maps com marcadores coloridos por status e bottom sheet de detalhes |
| Cadastrar Pet | Formulário com upload de foto, localização automática e geocoding |
| Vacinas | Carteira de vacinação por pet com status Em dia / Atrasada |
| Perfil | Dados do usuário, seus pets e acesso a favoritos e publicações |
| Detalhe do Pet | Foto, informações completas, favoritar e contato com o dono |
| Favoritos | Lista de pets favoritados armazenada localmente |
| Minhas Publicações | Lista de pets publicados pelo usuário com opções de editar e excluir |

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| Arquitetura | MVVM + LiveData + Coroutines |
| Autenticação | Firebase Authentication |
| Banco na nuvem | Firebase Firestore |
| Armazenamento de fotos | Firebase Storage |
| Banco local | Room (SQLite) |
| Mapas | Google Maps SDK for Android |
| Geocoding | Google Geocoding API (REST) |
| Localização | Google FusedLocationProviderClient |
| Carregamento de imagens | Glide |
| Navegação | Navigation Component + Safe Args |
| UI | Material Design 3 + ViewBinding |

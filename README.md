# Projecto de Aplicações Móveis - 2025/26

## Visão Geral

Este projeto consiste no desenvolvimento de uma aplicação móvel para a gestão de anúncios, implementada utilizando **Kotlin** e **Jetpack Compose** para a interface de utilizador. A aplicação segue o padrão de arquitetura **MVVM (Model-View-ViewModel)** e utiliza a biblioteca **Room** para persistência de dados local, simulando a interação com um *backend* através de dados codificados (*Mock Data*).

## Requisitos Implementados (TAREFA #8)

A implementação da GUI e a navegação entre ecrãs foram concluídas, com foco na modularidade.

### 1. Arquitetura e Componentes

*   **Interface de Utilizador:** Desenvolvida integralmente com **Jetpack Compose**.
*   **Arquitetura:** Segue o padrão MVVM.
*   **Persistência Local:** Utilização da biblioteca **Room** para a base de dados local (`AppDatabase.kt`).
*   **Gestão de Sessão:** Implementação de `SessionManager.kt` para gerir o estado de autenticação do utilizador.

### 2. Integração com Serviços Google

A aplicação integra-se com os serviços da Google para funcionalidades de localização:

*   **Captura de Coordenadas GPS:** Utilização do `LocationManager.kt` com o **Fused Location Provider** para obter a localização atual do dispositivo.
*   **Geocodificação:** Utilização do `GeocoderManager.kt` para converter coordenadas GPS em informações de endereço estruturadas (país, cidade, município).
*   **Visualização de Locais:** A `LocationsScreen.kt` está preparada para exibir os locais registados pelo utilizador num **Google Maps** (requer a configuração da chave API).

## Estrutura de Navegação

A aplicação é dividida em dois fluxos principais:

1.  **Autenticação (`AuthNavigation.kt`):**
    *   Login
    *   Registo
2.  **Conteúdo Principal (`MainNavGraph.kt`):** A navegação principal é gerida por uma barra de navegação inferior (Bottom Navigation Bar) que inclui:
    *   Home (`HomeScreen`)
    *   Meus Anúncios (`MyAdsScreen`)
    *   Locais (`LocationsScreen`)
    *   Tags (`TagsScreen`)
    *   Perfil (`ProfileScreen`)
    *   Criação de Anúncio (`CreateAdScreen`) - Acessível a partir do fluxo principal.

## Configuração e Execução

### Pré-requisitos

*   Android Studio (versão compatível com Kotlin e Jetpack Compose).
*   SDK do Android.

### Passos para Execução

1.  Clonar o repositório.
2.  Abrir o projeto no Android Studio.
3.  Sincronizar o projeto (Gradle Sync).
4.  Executar a aplicação num emulador ou dispositivo físico.

**Nota:** Para que a integração com o Google Maps e a geocodificação funcionem corretamente, é necessário obter uma **chave de API do Google Maps** e configurá-la no ficheiro `AndroidManifest.xml` do projeto.

## Estrutura de Pastas

A arquitetura do projeto segue uma estrutura modular e por camadas, alinhada com o padrão MVVM (Model-View-ViewModel):

| Pasta | Conteúdo Principal | Camada MVVM |
| :--- | :--- | :--- |
| `data/local` | Base de dados Room (DAOs, `AppDatabase.kt`), Mock Data. | Model |
| `data/model` | Entidades de dados (`Advertisement.kt`, `User.kt`, etc.). | Model |
| `data/repository` | Repositórios (`UserRepository.kt`, `LocationRepository.kt`, etc.). | Model |
| `ui/*` | Ecrãs e componentes de interface (Jetpack Compose). | View |
| `util` | Utilitários de sistema (`LocationManager.kt`, `GeocoderManager.kt`). | Infraestrutura |

## Estrutura de Dados (Modelos Principais)

Os modelos de dados principais são definidos no pacote `ao.co.isptec.aplm.projecto.data.model`:

| Modelo | Descrição |
| :--- | :--- |
| `User.kt` | Dados do utilizador. |
| `Location.kt` | Dados de localização (coordenadas e endereço geocodificado). |
| `Tag.kt` | Categorias/Tags. |
| `Advertisement.kt` | Dados do anúncio, incluindo referências a `User` e `Location`. |
| `AdvertisementTagCrossRef.kt` | Tabela de ligação para a relação N:M entre Anúncios e Tags. |
| `AdvertisementWithTags.kt` | Classe de relação para carregar um Anúncio e as suas Tags associadas. |

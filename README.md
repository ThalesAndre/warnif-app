# WIF - WarnIF (IFSP Campus Salto)

Aplicativo Android desenvolvido para Android Studio em **Kotlin + Jetpack Compose** com camada utilitária de regras institucionais e LGPD em **Java** (`br.edu.ifsp.salto.wif.domain.java`), baseado no **TAP**, **Documento de Visão**, **Protótipo W-IF**, **Atas de Reunião** e no **Diagrama de Casos de Uso (`Diagrama de Caso de Uso - WIF.asta`)**.

## Casos de Uso Implementados
- **Login**: Autenticação institucional por prontuário e senha SUAP, identificando automaticamente o perfil vinculado à conta.
- **Ver Avisos**: Feed de avisos com busca, filtros (*Todos*, *Minha turma*, *Campus*), contagem de não lidos, detalhe do comunicado e marcação como lido.
- **Ver Histórico**: Consulta de média geral, frequência, disciplinas por semestre e histórico completo (somente leitura, conforme escopo SUAP).
- **Cadastrar Aviso**: Publicação, rascunho, edição, anexo PDF até 10 MB, opção de notificação e verificação automática de conformidade LGPD.
- **Manter Turma**: Listagem, busca, criação e edição de turmas pelo Coordenador de Curso.
- **Manter Usuários**: Gestão de usuários (busca, filtros *Todos* / *Alunos* / *Servidores*, cadastro e edição por prontuário e perfil) pela Equipe CAE.

## Contas Institucionais Iniciais (Banco Local)
Senha padrão das contas iniciais: `ifsp2026`

| Perfil | Nome | Prontuário | E-mail institucional | Turma / Vínculo |
| :--- | :--- | :--- | :--- | :--- |
| **Equipe CAE** | Equipe CAE Salto | `SL1000100` | `cae.salto@ifsp.edu.br` | Campus Salto |
| **Aluno** | Mariana Oliveira | `SL3012456` | `sl3012456@aluno.ifsp.edu.br` | ADS 2024 • Noturno (Ingresso 2024) |
| **Professor** | Ricardo Almeida | `SL1023871` | `ricardo.almeida@ifsp.edu.br` | Análise e Desenvolvimento de Sistemas |
| **Coordenador** | Ana Beatriz Costa | `SL1021456` | `ana.costa@ifsp.edu.br` | Análise e Desenvolvimento de Sistemas |

## Como Abrir no Android Studio
1. Abra a pasta `WIF-app` no Android Studio.
2. Aguarde a sincronização do Gradle (Java 17 / Android SDK 35).
3. Execute o módulo `app` em um emulador ou dispositivo Android (API 26+).

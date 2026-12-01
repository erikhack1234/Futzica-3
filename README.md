# Futzica — APK via GitHub Actions

1. Crie/login em https://github.com.
2. Crie um repositório novo chamado `futzica` (pode ser Private).
3. Extraia este ZIP e envie TODO o conteúdo da pasta `Futzica_GitHub` para a raiz do repositório, preservando as pastas.
4. O repositório deve conter `app/`, `.github/`, `build.gradle`, `settings.gradle` e `gradle.properties`.
5. Abra Actions > Build Futzica APK > Run workflow. Um push na branch main também inicia a compilação.
6. Quando terminar com sucesso, abra a execução e baixe o artifact `Futzica-APK`.
7. Extraia o ZIP do artifact e instale `app-debug.apk`.

Este é um APK debug para teste. A reprodução depende de o site permitir WebView e da licença autorizar esse uso. O app não contorna DRM, autenticação nem controles de acesso.

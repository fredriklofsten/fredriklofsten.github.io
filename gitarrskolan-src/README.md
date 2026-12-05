# Gitarrskolan – Android-appen

Webbappen ligger i `../gitarrskolan/`. `build_apk.sh` packar den i en WebView-app (utan Gradle)
och lägger resultatet i `out/Gitarrskolan.apk`. Kopiera den sedan till `../gitarrskolan/Gitarrskolan.apk`.

- Appen visar filerna på `https://appassets.androidplatform.net/` så att mikrofonen och ljudfilerna fungerar.
- Mikrofonbehörigheten frågas första gången en mikrofonfunktion används.
- Signeringsnyckeln ligger inte i repot. Samma nyckel måste användas vid varje uppdatering,
  annars måste appen avinstalleras först (och sparade framsteg försvinner).

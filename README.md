# Concurrency Playground

Учебный desktop-проект для изучения проблем многопоточности в Java и Kotlin.

## Модули

- `core-java` — сценарии с классическими и продвинутыми проблемами многопоточности.
- `core-kotlin` — сценарии на coroutines/cancellation/mutex.
- `desktop-ui` — Swing интерфейс для запуска сценариев в режимах `BROKEN` и `FIXED`.

## Что уже включено

### Java

- `counter++` race vs `AtomicInteger`
- deadlock из-за lock order vs фиксированный порядок
- безопасный перевод денег между кошельками (небезопасный вариант vs ordered locks)
- синхронизация между сущностями Payment и Warehouse (без ожидания оплаты vs `CountDownLatch`)

### Kotlin

- игнорирование cancellation vs `ensureActive()`
- безопасный перевод денег между кошельками корутинами (без защиты vs `Mutex`)

## Как запустить

```bash
gradle :desktop-ui:run
```

Если в окружении нет Gradle, можно установить wrapper:

```bash
gradle wrapper
./gradlew :desktop-ui:run
```

## Идеи для следующего этапа

- visibility (`volatile`) и publication safety
- thread pool saturation + backpressure
- blocking queue producer-consumer
- `CompletableFuture` timeout/cancellation propagation
- Kotlin structured concurrency и supervisor scenarios

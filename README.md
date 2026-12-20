# java-bank

## ДЗ 13. Java IO HTTP

```sh
cd io-http
mvn compile
java -cp target/classes iohttp.TcpPingClient
java -cp target/classes iohttp.SimpleHttpFetcher
java -cp target/classes iohttp.HttpFileDownloader
java -cp target/classes iohttp.EndpointHealthChecker
```

## ДЗ 12. Java IO Files

```sh
cd io-files
mvn compile
java -cp target/classes iofiles.PathValidator
java -cp target/classes iofiles.NoteLogger
java -cp target/classes iofiles.EncodingConverter
java -cp target/classes iofiles.StreamingLogFilter
```

## ДЗ 11. Паттерны проектирования

```sh
cd design-patterns
mvn test
```

Порядок: Validation → Logging → Metrics → Observable → Caching → InMemory.

Сервис не потокобезопасный.

**Почему Validation снаружи?** Невалидный вызов отклоняется сразу: нет логов, метрик, событий и обращения к хранилищу.

**Metrics внутри Caching?** Будет замеряться только хранилище, попадания в кэш в метрики не попадут.

**Почему CachePolicy — Strategy?** Она не оборачивает сервис, а только решает, кэшировать ли результат. Её можно подменить, не меняя декоратор.

**Почему Observable — декоратор?** Он добавляет события к любому DataService, не меняя его. Observer — это то, как он рассылает события подписчикам.

**Что менять для потокобезопасности?** HashMap в InMemoryDataService и кэше, ArrayList подписчиков: заменить на ConcurrentHashMap и CopyOnWriteArrayList. Проверку и запись в кэш сделать атомарными.

## ДЗ 10. Time API

```sh
cd time-api
mvn test
```

## ДЗ 8. Валидация

```sh
cd validation
mvn test
```

## ДЗ 7. Коллекции

Тесты:

```
cd collections
mvn test
```

Эксперимент:

```
cd collections
mvn compile
java -cp target/classes CollectionPerformanceExperiment
```

Задания:

1. `collections/src/main/java/CustomList.java`, `CustomArrayList.java`, тесты в `CustomArrayListTest.java`
2. `collections/src/main/java/CollectionPerformanceExperiment.java`
3. `collections/src/main/java/Student.java`, `StudentRegistry.java`, тесты в `StudentRegistryTest.java`

Результаты (медиана из 7 замеров, 3 прогрева):

| Операция | Элементов | ArrayList, мкс | LinkedList, мкс |
|---|---|---|---|
| Добавление в конец | 10000 | 186 | 109 |
| Добавление в начало | 10000 | 3754 | 147 |
| Вставка в середину | 10000 | 1945 | 38290 |
| Доступ по индексу | 10000 | 165 | 33268 |
| Удаление из начала | 10000 | 3685 | 152 |
| Удаление из конца | 10000 | 206 | 168 |

Выводы:

В конце оба списка добавляют и удаляют за O(1), время близкое: ArrayList иногда расширяет массив, LinkedList выделяет узел на каждый элемент.
В начале ArrayList медленнее, потому что сдвигает все элементы, а LinkedList только меняет ссылки.
При вставке в середину LinkedList проигрывает: позицию надо искать проходом по узлам за O(n).
ArrayList тоже сдвигает половину массива, но копирование идёт подряд в памяти и работает быстро.
Доступ по индексу у ArrayList O(1), а LinkedList каждый раз идёт по цепочке узлов.
Узлы LinkedList разбросаны по памяти, поэтому у него хуже локальность данных.

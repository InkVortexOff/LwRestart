# LwRestart

[![Paper](https://img.shields.io/badge/Paper-1.21-2f6fb3?style=flat-square)](https://papermc.io/)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21-3fa34d?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Version](https://img.shields.io/badge/version-1.0.0-blue?style=flat-square)

Рестарт сервера с боссбаром и оповещениями в чате

[Скачать последний релиз](https://github.com/InkVortexOff/LwRestart/releases/latest) · [Все релизы](https://github.com/InkVortexOff/LwRestart/releases) · [Сообщить о проблеме](https://github.com/InkVortexOff/LwRestart/issues)

## Возможности

- **Рестарт сервера с боссбаром и оповещениями в чате**
- Команда `/lwrestart` — Запускает обратный отсчёт до рестарта
- Гибкая конфигурация (`config.yml`): разделы `settings`, `messages`.

## Команды

| Команда | Описание |
| --- | --- |
| `/lwrestart` | Запускает обратный отсчёт до рестарта · `/lwrestart <секунды|5m|cancel|status>` |

## Права

| Право | Назначение |
| --- | --- |
| `lwrestart.admin` | Запуск и отмена рестарта |
| `lwrestart.status` | Просмотр статуса рестарта |

## Установка

1. Скачайте `LwRestart-1.0.0.jar` со страницы релизов.
2. Положите jar в папку `plugins/` сервера Paper.
3. Запустите сервер — конфигурация появится в `plugins/LwRestart/config.yml`.

## Сборка из исходников

```bash
mvn clean package
```

## Автор

Разработано студией **InkVortexOff**.

## Лицензия

MIT — см. файл [LICENSE](LICENSE).

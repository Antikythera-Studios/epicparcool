# 🌱 Contributing

This guide is for developers interested in contributing to Epic ParCool.

> [!NOTE]
> Please [create an issue](https://github.com/Antikythera-Studios/epicparcool/issues/new/choose) before working on
> medium to large changes.

## 📜 Code of Conduct

Please review our [Code of Conduct](./CODE_OF_CONDUCT.md) before participating in this project.

## 📋 Prerequisites

- [git](https://git-scm.com/) and a [Java JDK](https://adoptium.net/temurin/releases):
    - **1.21.1**: [21](https://adoptium.net/temurin/releases?version=21)
    - **1.20.1**: [17](https://adoptium.net/temurin/releases?version=17)

## 🍴 Making a change

1. Fork the repository and clone your fork.
2. Create a branch from the Minecraft version you are changing (`1.21.1` or `1.20.1`).
3. Make your changes, test them, and open a pull request against the same branch.

Every pull request is reviewed before it is merged.

## 🧪 Testing

```shell
./gradlew build
./gradlew runClient
./gradlew runServer
```

- Test the move you changed in battle mode **and** in vanilla mode.
- If you changed a mixin, also test the built JAR in a normal Minecraft instance.
- Client-only mixins go in the `client` list of the mixin config, or dedicated servers will complain.

## ⚙️ Development notes

- Update [`CHANGELOG.md`](CHANGELOG.md) whenever you make changes, one simple line for each.
- Library versions are in `gradle/libs.versions.toml`, supported version ranges are in `gradle.properties`.
- If a bug also happens without this addon, report it to
  [Epic Fight](https://github.com/Antikythera-Studios/epicfight/issues) or
  [ParCool](https://github.com/alRex-U/ParCool/issues) instead.
- For code style, follow the [Epic Fight guide](https://github.com/Antikythera-Studios/epicfight/blob/1.21.1/CONTRIBUTING.md#-code-style--recommendations).

## 📄 License

Code contributions are licensed under the [GNU LGPL v3.0](LICENSE). Assets fall under [LICENSE-ASSETS](LICENSE-ASSETS).

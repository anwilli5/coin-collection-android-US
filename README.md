<!-- markdownlint-disable MD033 -- inline HTML for the header, badges and screenshots -->
<h1 align="center">
  <img alt="" src="fastlane/metadata/android/en-US/images/icon.png" width="110"><br>
  Coin Collection
</h1>

<p align="center"><em>Keep track of the U.S. coins you have, and the ones you're missing</em></p>

<p align="center">
  <a href="https://github.com/anwilli5/coin-collection-android-US/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/anwilli5/coin-collection-android-US"></a>
  <a href="https://github.com/anwilli5/coin-collection-android-US/actions/workflows/gradle.yml"><img alt="Build status" src="https://img.shields.io/github/actions/workflow/status/anwilli5/coin-collection-android-US/gradle.yml?branch=main&amp;label=build"></a>
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-blue"></a>
</p>

Coin Collection is a free, open-source Android app for collectors of U.S. coins. Pick from more than 50 types of
collection, from early half cents to modern quarters, then tap each coin as you find it. You can also record quantities,
grades and notes for each coin. The app works offline and doesn't ask for internet access.

<p align="center">
  <img src="images/screenshots/small/main_screen.png" alt="Home screen with a list of collections" width="200">
  <img src="images/screenshots/small/lincoln_cents_screen.png" alt="Lincoln cents in the simple view" width="200">
  <img src="images/screenshots/small/presidential_dollars_screen.png" alt="Presidential dollars in the simple view" width="200">
  <img src="images/screenshots/small/morgan_dollars_screen.png" alt="Morgan dollars in the advanced view" width="200">
</p>

## Download the app

<p>
  <a href="https://play.google.com/store/apps/details?id=com.spencerpages"><img alt="Get it on Google Play" height="64" src="images/google-play-badge.png"></a>
  <a href="https://www.amazon.com/dp/B00KZ7PYPY"><img alt="Available at Amazon Appstore" height="64" src="images/amazon-appstore-badge.png"></a>
  <a href="https://f-droid.org/packages/com.spencerpages/"><img alt="Get it on F-Droid" height="64" src="images/fdroid-repo-badge.png"></a>
</p>
<!-- markdownlint-enable MD033 -->

## Features

### Track your coins

- Tap a coin to mark it as collected, and lock a collection to prevent accidental changes
- Switch to the advanced view to record quantities (1 to 25+), grades (P-1 to PF-70) and notes
- Filter by all, collected or missing coins

### Make each collection your own

- Create as many collections as you like, and rename, copy or reorder them
- Include proofs, satin finish coins and West Point mint coins where they apply
- Add, edit, copy or delete individual coins, and change a coin's image

### Keep your data safe

- Back up and restore your collections, automatically or by hand
- Export your collections to a file to share them or move to another device

## Using the app

The [Using the App wiki](https://github.com/anwilli5/coin-collection-android-US/wiki/Using-the-App) shows how to create,
reorder, copy, export and import collections.

## Supported collections

| Type | Collections |
| --- | --- |
| Half cents and cents | Half Cents, Large Cents, Small Cents, Indian Head Cents, Lincoln Cents |
| Two and three cents | Two Cents, Three Cents |
| Half dimes and nickels | Half Dimes, All Nickels, Liberty Head Nickels, Buffalo Nickels, Jefferson Nickels |
| Dimes | Dimes, Early Dimes, Barber Dimes, Mercury Dimes, Roosevelt Dimes, Silver Dimes |
| Twenty cents | Twenty Cents |
| Quarters | Quarters, Early Quarters, Barber Quarters, Standing Liberty Quarters, Washington Quarters, Silver Quarters, Clad Quarters, State Quarters (including D.C. and Territories), National Park Quarters, American Women Quarters |
| Half dollars | Half-Dollars, Early Half Dollars, Barber Half Dollars, Walking Liberty Half Dollars, Franklin Half Dollars, Kennedy Half Dollars, Silver Half Dollars |
| Dollars | Early Dollars, Morgan Dollars, Peace Dollars, Eisenhower Dollars, Susan B. Anthony Dollars, Sacagawea/Native American Dollars, Presidential Dollars, American Innovation Dollars, American Innovation Dollars w/ Proofs, Small Dollars, Cartwheels, American Eagle Silver Dollars |
| Gold | First Spouse Gold Coins |
| Mixed sets | Coin Sets, Semiquincentennials, West Point Mint |

Missing one you collect? [Request it](https://github.com/anwilli5/coin-collection-android-US/issues/new/choose).

## Contributing

Pull requests are welcome! [CONTRIBUTING.md](CONTRIBUTING.md) explains how to send one, and the
[open issues](https://github.com/anwilli5/coin-collection-android-US/issues) are a good place to find something to work
on. You can also [report a problem or suggest a feature](https://github.com/anwilli5/coin-collection-android-US/issues/new/choose).

### Building from source

The app is written in Java and built with Gradle. You need the Android SDK and the JDK version named in
[.java-version](.java-version).

```bash
git clone https://github.com/anwilli5/coin-collection-android-US.git
cd coin-collection-android-US
./gradlew assembleDebug               # build the debug APKs
./gradlew testAndroidDebugUnitTest    # run the unit tests
./gradlew lintAndroidDebug            # run lint
```

On Windows, use `gradlew.bat`. The [Development wiki](https://github.com/anwilli5/coin-collection-android-US/wiki/Development)
covers setting up Android Studio and adding a new type of coin.

## License

Coin Collection is licensed under the [GNU General Public License v3.0](LICENSE). [NOTICE](NOTICE) covers the
third-party icons, and the app credits the sources of its coin images.

This app is not endorsed by the United States Mint.

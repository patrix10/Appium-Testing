# Appium checkout automation

Set the login credentials in `src\test\resources\config.properties`:

```properties
username=your-username
password=your-password
```

This local credentials file is excluded from Git. If it does not exist, copy
`config.properties.example` in the same folder and fill in your credentials.
Set the Appium server, device, and app settings in
`src\test\resources\appium-config.json`. Update `deviceName`, `udid`, and
`platformVersion` for the connected device (`adb devices` lists serials).
The `appiumJs` path supports environment variables such as `${APPDATA}`;
the default points to a global Windows npm installation of Appium. The `app`
path is relative to the project working directory. Connect the authorized
device and run `EndToEndFlowTest` from IntelliJ or with
`mvn '-Dtest=EndToEndFlowTest' test`.

The test logs in from the main menu, adds one backpack and two violet backpacks,
validates cart quantities and totals, then completes checkout using the demo
details in the test. The login page source is saved to
`src\test\resources\pageSources\LoginPage.xml`.

The Extent report is written to `src\reports\index.html`, with failure
screenshots in `src\reports\screenshots`. Page sources and screenshots
can contain app data, so handle the output accordingly.

Appium's default session reset can clear the demo app's existing data.

## Run in Jenkins

1. Put the project, including the APK and `Jenkinsfile`, in a Git repository
   accessible to Jenkins. Create a Pipeline job using **Pipeline script from
   SCM**, select the repository, and use `Jenkinsfile` as the script path.
2. Configure a Windows Jenkins agent with the label `android-appium`, Java 21,
   Maven, Node.js, Appium and its UiAutomator2 driver, and the Android SDK
   platform tools (`adb`) available to the agent account. Install Appium where
   the agent account's `APPDATA` makes the configured `appiumJs` path valid.
   Configure `ANDROID_HOME` and the agent's `PATH` for the SDK.
3. Connect and authorize the Android device on that agent. Update
   `appium-config.json` to match its serial, Android version, Appium path and
   APK. Dedicate the agent to this device with one executor; the flow starts
   its own Appium server on the configured port.
4. Add a Jenkins **Username with password** credential with ID
   `appium-demo-login`, containing the demo app login. Start the job with
   **Build Now**. The pipeline supplies `APP_USERNAME` and `APP_PASSWORD`
   without writing a credentials file; both must be set together. Locally,
   `config.properties` remains the fallback when neither variable is set.

Jenkins publishes the TestNG results and archives the Extent report and
failure screenshots from `target\extent-report`, including on test failure.
These artifacts can contain app data; restrict job and artifact access.
The configured device and Appium port must not be used by another job.

## iOS

The iOS suite lives in `src\test\java\com\appium\ios` (`base`, `pages`, `tests`) and
targets the [Sauce Labs My Demo App for iOS](https://github.com/saucelabs/my-demo-app-ios/releases).

Requirements: a Mac with Xcode, Appium and its driver (`appium driver install xcuitest`).
The tests can run on the Mac, or from Windows against an Appium server on that Mac.

1. Fill in `src\test\resources\ios-config.json`:
   - `serverUrl`: e.g. `http://<mac-ip>:4723`; leave blank to start Appium locally on the Mac.
   - `deviceName`, `platformVersion`, and `udid` (required for a real device).
   - `app`: path or URL of the `.app` zip (simulator) or signed `.ipa` (real device),
     as seen by the machine running the tests; with a remote server use a URL or an
     installed `bundleId` and leave `app` blank.
   - `xcodeOrgId`: your Apple team ID, for real devices only.
2. Run `mvn '-Dtest=IOSEndToEndFlowTest' test`.

Plain `mvn test` does not run the iOS device flow. Use `Jenkinsfile.ios` for a macOS
agent labelled `ios-appium`. Locators were derived from the app's source and have not
yet been verified on a device; check any failures with Appium Inspector.
There is no iOS version of `FirstAppiumProgram`, which tests the Android-only ApiDemos app.

# Privacy Policy

**Assignly for Windows, version 2.1**
**Effective date:** December 27, 2026

Assignly for Windows is a free app by danycli for students of COMSATS University Islamabad, Abbottabad Campus. It is a student project, not made, endorsed or supported by the university. This page says what the app keeps, what it sends, and to whom.

Version 1.x was a different app. Its policy is [still available here](https://github.com/danycli/AssignlyDesktop/blob/b7a6300f35a7ea5ba37718a238b3ee09a36dd929/PrivacyPolicy.md).

## In short

- Your password is encrypted on your computer and is sent only to the university.
- Your marks, attendance, fees, date sheet and files are kept on your computer. The developer never receives them.
- Once a day, the app tells the developer's server that it is in use, with a code made from your registration number.
- There are no ads and no tracking of what you do in the app.

## What is kept on your computer

| What | How |
|---|---|
| Your passwords for the university's sign-ins, and the key of your current session | Encrypted with a key that Windows keeps for your account |
| Your registration number, profile, photo, courses, timetable, date sheet, attendance, marks, results, fees and assignments | In the app's folder of your Windows account, so that you can see them offline. They are not encrypted. |
| Registration numbers used on this computer | Up to 10, to suggest them on the sign-in page. You can turn this off in Settings, and remove each one on the sign-in page. |
| Your PIN, if you use the app lock | Only in a scrambled form, never the PIN itself |
| Cookies of the university's portals | To keep you signed in there, and to remember that the portal's security check was passed |
| Settings and the app's list of notifications | In the app's folder |
| Files and PDFs you save | In the folder `Assignly Downloads` in your Downloads |

Anyone who can use your Windows account may be able to open this data. Protect the account with a password.

## What is sent, and to whom

### The university

The app signs in, reads your data and hands in the files you choose directly with the university's servers, over HTTPS:

- `mobiapi7878.cuiatd.edu.pk`, the university's app service
- `sis.cuiatd.edu.pk`, the student portal
- `atd-vc.comsats.edu.pk` and `atd-student.comsats.edu.pk`, the portal for hybrid courses, only if you connect it

Nothing of this passes through a server of the developer.

### Security checks on the portals

The student portal is protected by Cloudflare, and the sign-in of the hybrid portal uses Google reCAPTCHA. As in any browser, these companies receive technical data such as your IP address when their check runs. Only you can answer such a check; Assignly never does it for you.

### Counting users

To know how many students use Assignly, the app contacts the developer's server (`assignly-analytics.vercel.app`) once a day while you are signed in. It sends:

- a code made from your registration number
- that you use the Windows app, and its version
- when the app was first started on this computer

The server also stores the time of each contact. Your name, registration number, password, marks and files are **not** sent.

The code is always the same for the same student, so that someone who uses Assignly on a phone and a computer is counted once. It does not show your registration number, but it is not fully anonymous: someone who has the stored codes could find out whether a certain registration number is among them.

The server runs on Vercel and its database on Supabase. Like every website, they receive your IP address when they are contacted. The app does not send it separately, and the developer's program does not store it in the database. There is currently no switch to turn the counting off, and no fixed time after which the entries are deleted.

### GitHub

The app asks GitHub about once a day whether there is a new version, unless you turn off "App updates" in Settings, and whenever you click "Check for updates". If you click "Update now", the installer is downloaded from GitHub. GitHub receives your IP address, but nothing about you from the app.

## Deleting your data

- **Sign out** removes your academic data, photo, notifications, PIN and session from the app. If you chose to be remembered, your registration number and encrypted password stay for the next sign-in. The suggested registration numbers and what the student portal's security check remembers about this computer also stay.
- **Uninstalling** keeps the app's data by default, in case you install Assignly again. Turn on "Also delete my data" to remove it.
- **Files in `Assignly Downloads`** always stay until you delete them yourself.

What the university stores about you is up to the university; its own policies apply.

## Security

Connections use HTTPS, and passwords are encrypted by Windows. Still, no app and no computer is completely safe. Download Assignly only from [assignly.site](https://www.assignly.site) or the [releases on GitHub](https://github.com/danycli/AssignlyDesktop/releases).

## Changes

If the app starts to handle data differently, this page is updated along with it, and the date at the top changes. Earlier versions can be seen in the history of this file.

## Contact

Questions or concerns? [Open an issue](https://github.com/danycli/AssignlyDesktop/issues). Issues are public, so please do not write your registration number, password or other personal data there.

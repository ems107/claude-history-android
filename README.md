# claude-history-android

An Android app that puts [claude-history](https://github.com/ems107/claude-history) on your phone: your servers in a list, each one opening in an embedded browser already signed in, and **the notifications that the web app cannot raise itself**.

That last part is the whole reason this exists. claude-history has a bell, tones and a narrator, but not a single system notification — `Notification` is secure-context only, so it works on `127.0.0.1` and not on `http://<lan-ip>:7433`, which is exactly the address remote access is for. This app is the piece that was missing.

> **Status: all four halves are in, and in use.** The server list, the viewer, the notification service and the self-update all work against real servers — on the rugged handheld this was developed on and on a current Galaxy. What comes from here is a fix or an addition on top of that, rather than another half arriving. The one thing still taken on trust is that it comes back by itself after a restart.

## What it does

- **N servers.** Each one is an alias, an ordered list of URLs and your credentials. If the first URL does not answer — you are on the tunnel instead of the LAN, say — it tries the next. Drag a card to put the list in the order you want it, and switch a server off when you do not want to hear from it: it stops being watched, counted and openable, and keeps its address and password until you switch it back on.
- **A viewer that is already signed in.** The app logs in natively, and hands the session cookie to the embedded browser, so you never see the login page. The interface is claude-history's own: the viewer asks for it at the phone's width, and on a server new enough to have a phone layout that is what you get. The page opens with the whole screen: its bar is hidden behind a small tab at the top, which a tap opens and a sideways drag moves out of the way of whatever is under it. The bar has a desktop switch for the full width, and a zoom that does what a desktop browser's does — it re-lays the page out at the new size, so it always fits across and never leaves you scrolling sideways, and keeps doing so when you turn the phone. Pinching is still pinching, and still magnifies. All of it starts over each time you open a server.
- **Notifications that mirror the bell, and do not vanish on you.** Whatever `/api/notifications` says has stopped, your phone shows. A session you attend somewhere else — at the desk, in the browser, on another phone — does not make the notification vanish: it stays five more minutes, marked **✓ Read** and counting down, and then leaves on its own. A phone that buzzes and then has nothing to show for it by the time you pick it up is worse than one that tells you both things at once. One nobody has read stays until you deal with it. Tapping one opens that session in the viewer, and takes it with it. Pull one open and it quotes what the session actually stopped on — the command it is asking to run, the plan, the question — so you can tell from the lock screen whether it can wait.
- **What is going on, right now.** Each server says how many of its sessions are waiting for you, working, **finished**, or open and idle, and the numbers move on their own while you are looking at them. *Finished* is the one claude-history does not have: a session that ended its turn and nobody has read yet, told apart from the terminal somebody left open on Tuesday. Read it anywhere and it becomes idle. The same counts, added up, are on the permanent notification.
- **Its own updates.** The app checks its GitHub releases, verifies the APK's SHA-256 and installs it over itself.

## Installing

There is no Play Store listing. Download the APK from [releases](https://github.com/ems107/claude-history-android/releases) and open it; Android will ask you to allow installing from that source. Every later version can install itself from inside the app.

Because updates install over the app, **every release is signed with the same key**. An APK from anywhere else will not install on top of one from here.

### Play Protect will probably refuse it

On a phone with Google's services, expect *"App scan recommended"* and then *"Harmful app blocked"*. It is a false positive, and a predictable one: Play Protect has never seen this app, its signing key has no reputation, and it asks permission to install packages — which is exactly what a dropper does. Google's own scan of a release here answered *potentially unwanted*, with nothing behind it but those facts.

Sending the app to Google for scanning is what produces that verdict, so it does not help. What works: on the dialog, open **More details** and choose **Install without scanning**. It asks for your fingerprint or PIN, and then installs.

**It asks every time, not only on the first install** — measured across four releases here — so an update from inside the app hits the same dialog. That is why a blocked install now says so in those words, instead of reporting `INSTALL_FAILED_VERIFICATION_FAILURE` and leaving you to guess.

## Updating

Once a day the app makes **one small conditional request to `api.github.com`**, asking whether a newer release exists. Apart from the servers you added yourself, that is the only host it ever talks to. It downloads nothing, and the switch that turns it off is in Settings.

When there is a new version, Settings offers it: the APK is downloaded, checked against the `checksums.txt` published beside it, and handed to Android — which asks you before replacing anything.

## What it asks of your phone, and why

| Permission | What breaks without it |
| --- | --- |
| Notifications | the whole point of the app |
| Run in the background without battery restrictions | the connection is dropped while the screen is off, so stops arrive late or not at all |
| Install unknown apps | only the self-update; you can always install the APK by hand instead |
| Start at boot | the app has to be opened by hand after every restart |
| Vibrate | the terminal's keys do not shake the phone when you press them |

It keeps **one permanent low-priority notification** while it is watching. That is not a choice: Android only lets an app hold a connection in the background if it shows one. It is not wasted, either — it carries the totals, and pulled open it lists every server with its own.

## What it needs from the server

Remote access must be **on** in claude-history's settings, with a username and password set, and the port allowed through the Windows firewall — all three are explained in that project's own README. The app talks to a server exactly as a browser on the LAN does, over plain HTTP.

**If the phone cannot reach the server, no notification arrives.** There is no push service in the middle: no Google, no relay, no account. Off the LAN and off the tunnel, the app is quiet — and so is everything else, since you could not have opened the session either.

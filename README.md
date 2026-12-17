# JobDash

An Android app where people in Ghana offer services and post jobs they need done.

Someone posts a service or a job, others request or apply with a price, the owner accepts, they
chat, the client marks the job as done and leaves a review.

Built with Kotlin, Jetpack Compose and [Supabase](https://supabase.com) (login, database, photos and
live updates).

## Run it

Open the project in Android Studio and press Run, or:

```
sh ./gradlew installDebug
```

## Supabase settings

These are set in the [dashboard](https://supabase.com/dashboard/project/wynaxlqhkzderawtmmaf), not
in code.

1. **Authentication > URL Configuration > Redirect URLs**: add `jobdash://auth/**`. Without it, links
   in emails can't open the app, and password reset doesn't work.
2. **Authentication > Emails > SMTP Settings**: connect an email service. Supabase's own only sends
   to members of the Supabase team, so nobody else can sign up until this is done. To try the app
   without it, turn off **Confirm email** under Authentication > Sign In / Providers > Email, and
   turn it back on before launch.

Problem reports from the app are in the `feedback` table.

## Where things are

- `app/src/main/java/com/example/composejob/data`: everything that talks to Supabase
- `app/src/main/java/com/example/composejob/ui`: screens, by area
- `supabase/migrations`: the database and its rules for who may see and change what. The key in the
  app is public, so these rules are what protects people's data.

The Archivo typeface is used under the [Open Font License](licenses/Archivo-OFL.txt).

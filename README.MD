# Recipe Roulette

CSCI 4237 Project 2. An Android app (Jetpack Compose) for deciding what to cook.

- Shake your phone (accelerometer) or tap Shuffle for a random recipe
- Search recipes by name or main ingredient (TheMealDB API)
- Save favorites and build a shopping list (Firebase Realtime Database)
- Firebase Authentication login and sign up
- English and Spanish

## Running the project
API keys are not included in this repo. To build it, add:
1. `app/google-services.json` from a Firebase project with Email/Password Auth and Realtime Database enabled
2. `app/src/main/res/values/MealKey.xml`:
   <resources><string name="meal_api_key" translatable="false">1</string></resources>
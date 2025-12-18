 ### 1.Why compose navigation?  
A state `selectedview` inside **loginView** itself is necessary so that the redirection logic is possible in this view. But this would be a duplicate with the `selctedview` in **mainView**. To have a single source of truth we need `compose.navigation`, or the central “selectedview” inside mainViewmodel (a little bit chaotic right now)

### 2.the structure:  
```
   com.example.shiftplanningapp
   ├─ navigation/            # Compose Navigation setup
   │   ├─ NavRoutes.kt       # Defines all route names as constants
   │   └─ AppNavGraph.kt     # Sets up starting point and all route-destinations
   │
   ├─ ui/
   │   ├─ screens/           
   │
   │
   └─ MainActivity.kt        # Entry point, sets up NavController and NavGraph
```

#### 3. For a new screen (for example `shiftPlaningScreen`) to be navigated to, one way would be to add these:
- `const val ShiftPlaning = "ShiftPlaning"` in *NavRoutes.kt*
- composable(NavRoutes.ShiftPlaning) { ShiftPlaningScreen()} in *AppNavGraph.kt*



#### 4. one way to navigate to Screen B in screen A:
- pass the `navController:NavHostController` as parameter in A
- navigate to B with `navController.navigate(NavRoutes.B)`

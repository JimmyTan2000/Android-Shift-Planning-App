 ### 1.compose navigation 
 Compose navigation is another way to do screen-switch other than the state-based approach, where we don't need to maintain a state
and render one screen based on the state value, instead we render all screens and navigate between them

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

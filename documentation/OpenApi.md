# OpenAPI Integration in Template App

This project uses **OpenAPI Generator** to generate API clients, models, and infrastructure for network communication using **Retrofit2 + OkHttp**.

---

## How to Generate API Code

Run the following command to generate the API client and models from `openapi.yaml`:

```sh
./gradlew openApiGenerate build
```

## YAML Validation
```sh
openapi-generator validate -i app/openapi/openapi.yaml
```

## Where is the Generated Code?
```bash
app/src/main/java/generated/android/template.data.model/
├── apis/            # API interfaces (e.g., UserApi.kt)
├── models/          # Data models (e.g., UserModel.kt)
└── infrastructure/  # API client setup and helpers
```

## Using the API Client
### Inject the API into a Repository

```kotlin
class UserRepository @Inject constructor(private val userApi: UserApi) {
    suspend fun getUser(userId: Int): ApiResponse<UserModel> {
        return ResponseParser.parseResponse {
            userApi.getUserById(userId)
        }
    }
}
```

### Calling the API from a ViewModel

```kotlin
@HiltViewModel
class UserViewModel @Inject constructor(private val userRepository: UserRepository) : ViewModel() {
    private val _user = MutableLiveData<ApiResponse<UserModel>>()
    val user: LiveData<ApiResponse<UserModel>> = _user

    fun fetchUser(userId: Int) {
        viewModelScope.launch {
            _user.value = userRepository.getUser(userId)
        }
    }
}
```

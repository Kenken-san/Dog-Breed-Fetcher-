package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        // return statement included so that the starter code can compile and run.
        String url = "https://dog.ceo/api/breeds/list/all";
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            String jsonData = response.body().string();
            JSONObject data = new JSONObject(jsonData);

            if (data.getString("status").equals("error")) {
                throw new BreedNotFoundException(data.getString("message"));
            }

            JSONObject message = data.getJSONObject("message");
            if (!message.has(breed)) {
                throw new BreedNotFoundException("Breed not found: " + breed);
            }

            JSONArray arr = message.getJSONArray(breed);
            List<String> subBreeds = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++ ) {
                subBreeds.add(arr.getString(i));
            }
            return subBreeds;
        } catch (IOException e) {
            throw new BreedNotFoundException(e.getMessage());
        }
    }
}
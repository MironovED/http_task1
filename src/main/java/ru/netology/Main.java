package ru.netology;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import ru.netology.dto.Fact;

import java.io.IOException;
import java.util.List;

public class Main {
    private static final String uri = "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";
    private static final ObjectMapper mapper = new ObjectMapper(); // джексон, десериализует в объект Fact

    public static void main(String[] args) {
        try {
            CloseableHttpClient httpClient = createHttpClient();
            HttpGet request = new HttpGet(uri); // создаем Get запрос
            request.setHeader("Accept", "application/json");
            CloseableHttpResponse response = httpClient.execute(request); // выполняем запрос

            try {
                String jsonResponse = EntityUtils.toString(response.getEntity()); // получаем сущность тела ответа
                List<Fact> facts = mapper.readValue(jsonResponse, new TypeReference<List<Fact>>() { // TypeReference обертка для List
                });
                facts.stream()
                        .filter(value -> value.getUpvotes() != null && value.getUpvotes() > 0)
                        .forEach(System.out::println);
            } finally {
                response.close(); // обязательно закрыть
                httpClient.close(); // обязательно закрыть
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // создаем CloseableHttpClient
    public static CloseableHttpClient createHttpClient() {
        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build();
        return httpClient;
    }
}

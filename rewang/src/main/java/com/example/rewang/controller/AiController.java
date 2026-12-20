
package com.example.rewang.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@RestController
@RequestMapping("/petugas/ai")
public class AiController {

    @Value("${rewang.ai.api-key:}")
    private String apiKey;

    @Value("${rewang.ai.model:gemini-2.5-flash}")
    private String model;

    private final RestClient restClient = RestClient.create();

    @PostMapping(
        value = "/chat",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>> chat(
            @RequestBody Map<String, Object> request) {

        try {
            // Validasi API Key
            if (apiKey == null || apiKey.isBlank()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "error", "API Key Gemini belum dikonfigurasi."
                    ));
            }

            // Ambil pesan dari frontend
            String message = "";

            if (request.get("message") != null) {
                message = request.get("message").toString();
            } else if (request.get("prompt") != null) {
                message = request.get("prompt").toString();
            }

            if (message.isBlank()) {
                return ResponseEntity.badRequest()
                    .body(Map.of(
                        "error", "Pesan tidak boleh kosong."
                    ));
            }

            // Instruksi khusus AI REWANG
            String systemPrompt = """
                Kamu adalah REWANG AI Assistant,
                asisten virtual untuk aplikasi manajemen bantuan bencana.

                Tugas utama:
                1. Membantu petugas dalam pengelolaan bantuan bencana.
                2. Memberikan informasi mengenai logistik.
                3. Membantu pengelolaan stok barang.
                4. Membantu proses distribusi bantuan.
                5. Membantu memahami laporan kejadian bencana.
                6. Memberikan saran penanganan bencana.
                7. Membantu administrasi dan pekerjaan petugas.

                Aturan menjawab:
                - Gunakan bahasa Indonesia.
                - Jawab dengan ramah, jelas, dan mudah dipahami.
                - Berikan jawaban yang relevan dengan aplikasi REWANG.
                - Gunakan daftar atau langkah-langkah jika diperlukan.
                - Jangan mengarang data stok, laporan, atau database.
                - Jika tidak mengetahui suatu informasi, katakan dengan jujur.
                - Prioritaskan keselamatan dalam situasi darurat.

                Kamu adalah asisten aplikasi REWANG.
                """;

            String fullPrompt = systemPrompt
                    + "\n\nPesan petugas: "
                    + message;

            // Membuat request Gemini
            Map<String, Object> body = Map.of(
                "contents", List.of(
                    Map.of(
                        "role", "user",
                        "parts", List.of(
                            Map.of("text", fullPrompt)
                        )
                    )
                ),
                "generationConfig", Map.of(
                    "temperature", 0.7,
                    "maxOutputTokens", 2048
                )
            );

            // URL Gemini API
            String url =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                + model
                + ":generateContent";

            // Mengirim request ke Gemini
            Map<?, ?> result = restClient.post()
                .uri(url)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

            if (result == null) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                        "error", "Tidak ada respons dari Gemini."
                    ));
            }

            // Mengambil candidates
            List<?> candidates =
                (List<?>) result.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                        "error", "Gemini tidak memberikan jawaban."
                    ));
            }

            // Mengambil isi jawaban
            Map<?, ?> candidate =
                (Map<?, ?>) candidates.get(0);

            Map<?, ?> content =
                (Map<?, ?>) candidate.get("content");

            List<?> parts =
                (List<?>) content.get("parts");

            StringBuilder replyBuilder = new StringBuilder();

            for (Object partObject : parts) {
                Map<?, ?> part = (Map<?, ?>) partObject;

                if (part.get("text") != null) {
                    replyBuilder.append(
                        part.get("text").toString()
                    );
                }
            }

            String reply = replyBuilder.toString();

            if (reply.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                        "error", "Jawaban Gemini kosong."
                    ));
            }

            // Mengembalikan respons ke frontend
            return ResponseEntity.ok(Map.of(
                "reply", reply,
                "response", reply,
                "message", reply
            ));

        } catch (RestClientResponseException e) {

            System.err.println(
                "Gemini HTTP Status: " + e.getStatusCode()
            );

            System.err.println(
                "Gemini Error: " + e.getResponseBodyAsString()
            );

            return ResponseEntity
                .status(e.getStatusCode().value())
                .body(Map.of(
                    "error",
                    "Gagal menghubungi Gemini API. Status: "
                    + e.getStatusCode().value()
                ));

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "error",
                    "Terjadi kesalahan pada AI Assistant REWANG."
                ));
        }
    }
}

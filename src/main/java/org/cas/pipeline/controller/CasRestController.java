package org.cas.pipeline.controller;

import org.cas.pipeline.service.IngestionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/cas")
@SuppressWarnings("unused")
public class CasRestController {

    private final IngestionService ingestionService;
    private final ChatClient chatClient;

    public CasRestController(IngestionService ingestionService, ChatClient.Builder builder, VectorStore vectorStore) {
        this.ingestionService = ingestionService;
        this.chatClient = builder.defaultAdvisors(new QuestionAnswerAdvisor(vectorStore)).build();
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file")MultipartFile file) {
        try {
            this.ingestionService.ingestPDF(file.getResource());
            return ResponseEntity.ok("File uploaded successfully");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.badRequest().body("Failed to upload file");
        }
    }

    @PostMapping("/ask")
    public ResponseEntity<?> askQuery(@RequestParam("query") String query) {
        try {
            String response = this.chatClient.prompt().user(query).call().content();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to response");
        }
    }
}

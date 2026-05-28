package org.cas.pipeline.service;

import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class IngestionService {

    private final VectorStore vectorStore;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingestPDF(Resource pdf) {
        var config = PdfDocumentReaderConfig.builder().withPagesPerDocument(PdfDocumentReaderConfig.ALL_PAGES).build();
        var pdfReader = new PagePdfDocumentReader(pdf, config);
        var textSplitter = new TokenTextSplitter(800, 150, 5, 10000, true);
        var chunks = textSplitter.split(pdfReader.get());
        this.vectorStore.accept(chunks);
    }
}

// https://www.youtube.com/watch?v=r58Cf_kc_bY
// https://www.youtube.com/watch?v=eScSGh2kAX4

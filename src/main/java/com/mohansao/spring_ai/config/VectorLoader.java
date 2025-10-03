package com.mohansao.spring_ai.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.List;

//@Configuration
public class VectorLoader { // stores in imMemoryData

    @Value("classpath:/Indian_Constitution.pdf")
    private Resource pdfResource;

    @Bean
    SimpleVectorStore simpleVectorStore(EmbeddingModel embeddingModel) {

        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        File vectorStoreFile =
                new File("E:\\Sonali Practice\\AI Integration with Spring boot\\spring-ai\\src\\main\\resources\\vector-store.json");
        if (vectorStoreFile.exists()) {
            System.out.println("Loaded vector store file !");
            vectorStore.load(vectorStoreFile);
        } else {
            System.out.println("Creating Vector Store");
            PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                    .withPagesPerDocument(1)
                    .build();
            PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource, config);

            var textSplitter = new TokenTextSplitter();
            List<Document> docs = textSplitter.apply(reader.get());
            vectorStore.add(docs);
            vectorStore.save(vectorStoreFile);
            System.out.println("Vector store created successfully");
        }
        return vectorStore;
    }
}

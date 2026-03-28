package com.spring.ai._4rag;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.ParagraphPdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@Profile("redis")
public class RedisDataIngestion {

    public static final Logger log = LoggerFactory.getLogger(RedisDataIngestion.class);

    private final RedisVectorStore vectorStore;

    @Value("classpath:/docs/article_thebeatsept2024.pdf")
    private Resource marketResearchData;

    public RedisDataIngestion(RedisVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void init() {
        long count = vectorStore.count();
        log.info("Current data size in the Redis vector store: {}", count);
        if (count == 0) {
            log.info("Loading PDF into Redis VectorStore");
            PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                    .withPageExtractedTextFormatter(new ExtractedTextFormatter.Builder()
                            .withNumberOfBottomTextLinesToDelete(0)
                            .build())
                    .withPagesPerDocument(1)
                    .build();
            ParagraphPdfDocumentReader pdfReader = new ParagraphPdfDocumentReader(marketResearchData, config);
            TokenTextSplitter textSplitter = TokenTextSplitter.builder().build();
            vectorStore.accept(textSplitter.apply(pdfReader.get()));
            log.info("PDF data loaded to Redis vector store");
            log.info("Current data size in the Redis vector store after loading: {}", vectorStore.count());
        }
    }
}


package com.erenavci.elasticsearchdemo.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.erenavci.elasticsearchdemo.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ElasticsearchClient elasticsearchClient;
    private static final String INDEX_NAME = "products";

    @Autowired
    public ProductService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    // CREATE
    public String createProduct(Product product) throws IOException {
        IndexRequest<Product> request = IndexRequest.of(i -> i
                .index(INDEX_NAME)
                .id(product.getId())
                .document(product)
        );

        IndexResponse response = elasticsearchClient.index(request);
        return response.result().name();
    }

    // READ
    public Product getProductById(String id) throws IOException {
        GetRequest getRequest = GetRequest.of(g -> g
                .index(INDEX_NAME)
                .id(id)
        );

        GetResponse<Product> response = elasticsearchClient.get(getRequest, Product.class);
        return response.found() ? response.source() : null;
    }

    // READ ALL
    public List<Product> getAllProducts() throws IOException {
        SearchRequest searchRequest = SearchRequest.of(s -> s
                .index(INDEX_NAME)
                .query(q -> q.matchAll(m -> m))
        );

        SearchResponse<Product> searchResponse = elasticsearchClient.search(searchRequest, Product.class);

        List<Product> productList = new ArrayList<>();
        for (Hit<Product> hit : searchResponse.hits().hits()) {
            productList.add(hit.source());
        }

        return productList;
    }

    // UPDATE
    public String updateProduct(Product product) throws IOException {
        UpdateRequest<Product, Product> request = UpdateRequest.of(u -> u
                .index(INDEX_NAME)
                .id(product.getId())
                .doc(product)
        );

        UpdateResponse<Product> response = elasticsearchClient.update(request, Product.class);
        return response.result().name();
    }

    // DELETE
    public String deleteProduct(String id) throws IOException {
        DeleteRequest request = DeleteRequest.of(d -> d
                .index(INDEX_NAME)
                .id(id)
        );

        return elasticsearchClient.delete(request).result().name();
    }
}

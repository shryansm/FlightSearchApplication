package com.mmt.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConcurrentRequest {
    String url;
    boolean isParallel;
    int count;
}

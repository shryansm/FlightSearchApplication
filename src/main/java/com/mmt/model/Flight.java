package com.mmt.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "flights")
public class Flight {

    @Id
    private String id;

    private String flightNo;
    private String from;
    private String to;
    private int startTime;  // HHMM format (e.g., 930 = 09:30, 1445 = 14:45)
    private int endTime;    // HHMM format
    private int duration;   // in minutes (pre-calculated)
}
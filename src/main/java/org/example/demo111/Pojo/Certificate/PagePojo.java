package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagePojo<T> {
    private List<T> list;
    private Long total;
    private Integer page;
    private Integer size;
}

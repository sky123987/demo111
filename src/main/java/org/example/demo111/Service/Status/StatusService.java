package org.example.demo111.Service.Status;

import org.example.demo111.Pojo.Certificate.PageVOPojo;
import org.example.demo111.Pojo.Status.StatusPojo;

public interface StatusService {
    StatusPojo getOverView();

    Object getExpiring(PageVOPojo days);
}

package com.jaypeehood.backend.hostel;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class HostelService {

    private final HostelRepository hostelRepository;

    public HostelService(HostelRepository hostelRepository) {
        this.hostelRepository = hostelRepository;
    }

    public List<HostelResponse> listHostels() {
        return hostelRepository.findAllOrderedByCode();
    }
}

package id.ac.unsil.smartkebun.service;

import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import org.springframework.stereotype.Service;

/** Milik 117. */
@Service
public class AktuatorService {

    /** UC-11 / UC-12. */
    public LogAktuator nyalakan(Long bedengId, int menit) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public void matikan(Long bedengId) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}

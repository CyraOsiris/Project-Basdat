
package com.sistem.inventaris.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BarangController {

    @GetMapping("/katalog")
    public String katalog() {
        return "barang/katalog";
    }
}

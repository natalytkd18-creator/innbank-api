package com.innbank.innbank_api.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.innbank.innbank_api.dto.TipoCambio;


@FeignClient(name = "tipo-cambio", url = "${tipo-cambio.url}")
public interface TipoCambioClient {

    @GetMapping("/latest")
    List<TipoCambio> ultimo(@RequestParam("base") String base);
}

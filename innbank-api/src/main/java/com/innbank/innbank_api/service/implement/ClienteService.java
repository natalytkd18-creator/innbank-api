package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.exception.RecursoNoEncontradoException;
import com.innbank.innbank_api.repository.ClienteRepository;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.service.IClienteService;
@Service 
public class ClienteService implements IClienteService{
 //inyeccion por constructor de dependencias
    private final ClienteRepository clienteRepository;
    private final CuentaRepository cuentaRepository;

    public ClienteService(ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    public List<ClienteDto> readAllClientes() {
        return clienteRepository.findAll().stream().map(
            cliente -> convertirADto(cliente)
        ).toList();
    }

    @Override
    public ClienteDto readByNumero(Long numero) {
        ClienteEntity cliente = clienteRepository.findById(numero)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente " + numero));
        return convertirADto(cliente);
    }

    @Override
    public ClienteDto create(ClienteDtoRequest request) {
        ClienteEntity nuevo = new ClienteEntity(null, request.getNombre(), request.getApellidoPaterno(),
                request.getApellidoMaterno(), request.getTelefono(), request.getCorreo(), request.getPin());
        return convertirADto(clienteRepository.save(nuevo));
    }

   
    @Override
    public List<DepositoDtoResponse> readCuentas(Long numero) {
        if(!clienteRepository.existsById(numero)){
            throw new RecursoNoEncontradoException("No existe el cliente " + numero);
        }
        return cuentaRepository.findByCliente_IdCliente(numero).stream().map(
            cuenta -> new DepositoDtoResponse(cuenta.getIdCuenta(), numero, cuenta.getTipo(), cuenta.getSaldo())
        ).toList();
    }

    
    @Override
    @Transactional
    public DepositoDtoResponse abrirCuenta(Long numero, DepositoDtoRequest request) {
        
        String tipo = request.getTipo() == null ? "" : request.getTipo().trim().toUpperCase();
        if(!tipo.equals("AHORRO") && !tipo.equals("CORRIENTE")){
            throw new IllegalArgumentException("Tipo de cuenta no valido: usa AHORRO o CORRIENTE");
        }
        
        ClienteEntity cliente = clienteRepository.findById(numero)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente " + numero));

        CuentaEntity nueva = new CuentaEntity(cliente, tipo, BigDecimal.ZERO);
        CuentaEntity guardada = cuentaRepository.save(nueva);
        return new DepositoDtoResponse(guardada.getIdCuenta(), numero, guardada.getTipo(), guardada.getSaldo());
    }

    private ClienteDto convertirADto(ClienteEntity cliente) {
        return new ClienteDto(cliente.getIdCliente(), cliente.getNombre(), cliente.getApellidoPaterno());
    }
}

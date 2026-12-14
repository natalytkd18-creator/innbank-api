package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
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
        Optional<ClienteEntity> clienteEncontrado = clienteRepository.findById(numero);
        if(clienteEncontrado.isPresent()){
            return convertirADto(clienteEncontrado.get());
        }
        return null;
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
            return null; //el controlador responde 404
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
        
        Optional<ClienteEntity> clienteEncontrado = clienteRepository.findById(numero);
        if(clienteEncontrado.isEmpty()){
            return null; 
        }
        
        CuentaEntity nueva = new CuentaEntity(clienteEncontrado.get(), tipo, BigDecimal.ZERO);
        CuentaEntity guardada = cuentaRepository.save(nueva);
        return new DepositoDtoResponse(guardada.getIdCuenta(), numero, guardada.getTipo(), guardada.getSaldo());
    }

    private ClienteDto convertirADto(ClienteEntity cliente) {
        return new ClienteDto(cliente.getIdCliente(), cliente.getNombre(), cliente.getApellidoPaterno());
    }
}

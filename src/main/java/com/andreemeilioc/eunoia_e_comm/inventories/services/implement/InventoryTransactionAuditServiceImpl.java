package com.andreemeilioc.eunoia_e_comm.inventories.services.implement;

import com.andreemeilioc.eunoia_e_comm.inventories.mappers.InventoryTransactionAuditMapper;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.requests.InventoryTransactionAuditManualRequest;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses.InventoryTransactionAuditBasicResponse;
import com.andreemeilioc.eunoia_e_comm.inventories.models.entities.InventoryTransactionAudit;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryTransactionType;
import com.andreemeilioc.eunoia_e_comm.inventories.repositories.InventoryTransactionAuditRepository;
import com.andreemeilioc.eunoia_e_comm.inventories.repositories.InventoryTransactionAuditSpecification;
import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryTransactionAuditServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Set;

@Service
public class InventoryTransactionAuditServiceImpl implements InventoryTransactionAuditServiceContract {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private InventoryTransactionAuditRepository inventoryTransactionAuditRepository;
    @Autowired
    private InventoryTransactionAuditMapper inventoryTransactionAuditMapper;

    private final Set<InventoryReferenceType> orderAllowedType = Set.of(
            InventoryReferenceType.ORDER,
            InventoryReferenceType.ORDER_CANCEL,
            InventoryReferenceType.RETURNED
    );

    private final Set<InventoryReferenceType> manualAllowedType = Set.of(
            InventoryReferenceType.ADJUSTMENT,
            InventoryReferenceType.RESTOCK
    );

    @Transactional
    @Override
    public InventoryTransactionAuditBasicResponse additionOrderInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity) {
        return inventoryTransactionAuditMapper.inventoryTransactionAuditEntityToBasicResponse(
                processInventoryTransactionAudit(
                        product,
                        referenceType,
                        InventoryTransactionType.ADDITION,
                        referenceId,
                        quantity,
                        "ORDER"
                )
        );
    }

    @Override
    public InventoryTransactionAuditBasicResponse subtractionOrderInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity) {
        return inventoryTransactionAuditMapper.inventoryTransactionAuditEntityToBasicResponse(
                processInventoryTransactionAudit(
                        product,
                        referenceType,
                        InventoryTransactionType.SUBTRACTION,
                        referenceId,
                        quantity,
                        "ORDER"
                )
        );
    }

    @Override
    public InventoryTransactionAuditBasicResponse additionManualInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity) {
        return inventoryTransactionAuditMapper.inventoryTransactionAuditEntityToBasicResponse(
                processInventoryTransactionAudit(
                        product,
                        referenceType,
                        InventoryTransactionType.ADDITION,
                        referenceId,
                        quantity,
                        "MANUAL"
                )
        );
    }

    @Override
    public InventoryTransactionAuditBasicResponse subtractionManualInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity) {
        return inventoryTransactionAuditMapper.inventoryTransactionAuditEntityToBasicResponse(
                processInventoryTransactionAudit(
                        product,
                        referenceType,
                        InventoryTransactionType.SUBTRACTION,
                        referenceId,
                        quantity,
                        "MANUAL"
                )
        );
    }

    @Override
    public InventoryTransactionAuditBasicResponse manualInventoryAudit(String productId, InventoryTransactionAuditManualRequest request) {
        final InventoryTransactionType transactionType = InventoryTransactionType.valueOf(request.getTransactionType());
        final Product product = productRepository.getReferenceById(productId);
        final InventoryReferenceType referenceType = InventoryReferenceType.valueOf(request.getReferenceType());

        return transactionType.equals(InventoryTransactionType.ADDITION)
                ? additionManualInventoryAudit(product, referenceType, null, request.getQuantity())
                : subtractionManualInventoryAudit(product, referenceType, null, request.getQuantity());
    }

    @Override
    public Page<InventoryTransactionAuditBasicResponse> getAllDiscount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String productId,
            String referenceType,
            String transactionType,
            String referenceId
    ) {
        final InventoryReferenceType referenceTypeEnum = referenceType != null && !referenceType.isEmpty() ? InventoryReferenceType.valueOf(referenceType) : null;
        final InventoryTransactionType transactionTypeEnum = transactionType != null && !transactionType.isEmpty() ? InventoryTransactionType.valueOf(transactionType) : null;
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Specification<InventoryTransactionAudit> spec = Specification
                .where(InventoryTransactionAuditSpecification.inventoryTransactionAuditEqualProductId(productId))
                .and(InventoryTransactionAuditSpecification.inventoryTransactionAuditEqualReferenceType(referenceTypeEnum))
                .and(InventoryTransactionAuditSpecification.inventoryTransactionAuditEqualTransactionType(transactionTypeEnum))
                .and(InventoryTransactionAuditSpecification.inventoryTransactionAuditEqualReferenceId(referenceId));

        Page<InventoryTransactionAudit> inventoryTransactionAudits = inventoryTransactionAuditRepository.findAll(spec, pageable);

        return inventoryTransactionAudits.map(inventoryTransactionAudit -> inventoryTransactionAuditMapper.inventoryTransactionAuditEntityToBasicResponse(inventoryTransactionAudit));
    }

    private InventoryTransactionAudit processInventoryTransactionAudit(
            Product product,
            InventoryReferenceType referenceType,
            InventoryTransactionType transactionType,
            String referenceId,
            BigDecimal quantity,
            String typeService
    ){
        if (typeService.equals("ORDER")){
            if (!orderAllowedType.contains(referenceType))
                return null;
        } else {
            if (!manualAllowedType.contains(referenceType))
                return null;
        }

        InventoryTransactionAudit inventoryTransactionAudit = new InventoryTransactionAudit(
                null,
                transactionType,
                referenceType,
                referenceId,
                quantity,
                null,
                null,
                product
        );

        return inventoryTransactionAuditRepository.save(inventoryTransactionAudit);
    }
}

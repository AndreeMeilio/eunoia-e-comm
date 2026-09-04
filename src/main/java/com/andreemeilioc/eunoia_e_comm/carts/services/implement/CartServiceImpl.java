package com.andreemeilioc.eunoia_e_comm.carts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.carts.mappers.CartMapper;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartItemQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartItemBasicResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartItemRepository;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartRepository;
import com.andreemeilioc.eunoia_e_comm.carts.services.contract.CartServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.repositories.DiscountRepository;
import com.andreemeilioc.eunoia_e_comm.discounts.services.contract.DiscountServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartServiceContract {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private ProductRepository productRepositry;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private DiscountServiceContract discountServiceContract;

    @Transactional
    @Override
    public CartWithItemsResponse addItemToCart(ProductQuantityWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        Product product = checkForProductAvailability(
                productRepositry.findById(request.getProductId()).orElseThrow(
                        () -> new ResourceNotFoundException("Product with id " + request.getProductId() + " has not been found")
                ),
                request.getQuantity()
        );
        Cart cart = cartRepository.findByAccount(account).orElseGet(
                () -> cartRepository.save(new Cart(account))
        );

        Product finalProduct = product;
        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product).orElseGet(
                () -> new CartItem(
                        finalProduct, BigDecimal.ZERO, cart, null
                )
        );
        BigDecimal newQuantity = cartItem.getQuantity().add(request.getQuantity());
        cartItem.setQuantity(newQuantity);
        cartItem.setDiscount(discountServiceContract.checkForAvailabilityProductDiscount(request.getDiscountId(), product, newQuantity));
        cartItem = cartItemRepository.save(cartItem);
        cart.getCartItems().add(cartItem);

        Set<CartItemBasicResponse> items = convertingCartItemList(cart.getCartItems());
        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        response.setItems(items);
        return calculatePrices(response);
    }

    @Transactional
    @Override
    public CartWithItemsResponse removeItemToCart(String productId) {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        if (!cart.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You are forbidden to remove item from this cart");

        final Product product = productRepositry.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        final CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product).orElseThrow(
                () -> new ResourceNotFoundException("Cart Item with cart id and product id of " + cart.getId() + " " + productId + " has not been found")
        );
        cart.getCartItems().remove(cartItem);

        Set<CartItemBasicResponse> items = convertingCartItemList(cart.getCartItems());
        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        response.setItems(items);

        return calculatePrices(response);
    }

    @Override
    public CartWithItemsResponse getCartAccount() {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        if (!cart.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You are forbidden to get detail from this cart");

        final Set<CartItemBasicResponse> items = convertingCartItemList(cart.getCartItems());

        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        response.setItems(items);

        return calculatePrices(response);
    }

    @Transactional
    @Override
    public CartWithItemsResponse clearCartAccount() {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        if (!cart.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You are forbidden to clear item cart");

        cart.getCartItems().clear();

        return calculatePrices(cartMapper.cartEntityToWithItemsResponse(cart));
    }

    @Transactional
    @Override
    public CartWithItemsResponse updateQuantityCartItem(CartItemQuantityWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        if (!cart.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You are forbidden to update the quantity of the item from this cart");

        CartItem cartItem = cartItemRepository.findById(request.getCartItemId()).orElseThrow(
                () -> new ResourceNotFoundException("Cart item with id " + request.getCartItemId() + " has not been found")
        );

        Discount discount = discountServiceContract.checkForAvailabilityProductDiscount(request.getDiscountId(), cartItem.getProduct(), request.getQuantity());

        if (request.getQuantity().compareTo(BigDecimal.ZERO) == 0){
            cart.getCartItems().remove(cartItem);
        } else {
            cartItem.setQuantity(request.getQuantity());
            cartItem.setDiscount(discount);
        }

        Set<CartItemBasicResponse> items = convertingCartItemList(cart.getCartItems());
        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        response.setItems(items);

        return calculatePrices(response);
    }

    private Product checkForProductAvailability(Product product, BigDecimal quantity){
        if (product.getStatus().equals(ProductStatusEnum.DEACTIVATED))
            throw new BussinessRequirementInvalidException("Product with id " + product.getId() + " has been deactivated");

        if (product.getStock().compareTo(quantity) < 0)
            throw new BussinessRequirementInvalidException("Product stock only has " + product.getStock() + " items left");

        return product;
    }

    private Set<CartItemBasicResponse> convertingCartItemList(Set<CartItem> listItems){
        return listItems.stream().map(item -> {
            ProductCalculatedDiscountResponse calculatedProductDiscount = discountServiceContract.calculateProductDiscount(item.getProduct(), item.getDiscount());

            return new CartItemBasicResponse(
                    item.getId(),
                    item.getQuantity(),
                    null,
                    calculatedProductDiscount.getProductWithDiscount(),
                    calculatedProductDiscount.getDiscount()
            );
        }).collect(Collectors.toSet());
    }

    private CartWithItemsResponse calculatePrices(CartWithItemsResponse response){
        BigDecimal totalCartPrice = BigDecimal.valueOf(0.00);
        Set<CartItemBasicResponse> tempCartItem = new HashSet<>();

        for (CartItemBasicResponse cartItemBasicResponse: response.getItems()){
            BigDecimal totalItemPrice = cartItemBasicResponse.getProduct().getProductUnitPriceAfterDiscount().multiply(cartItemBasicResponse.getQuantity()).setScale(2, RoundingMode.HALF_UP);
            cartItemBasicResponse.setTotalPrice(totalItemPrice);

            totalCartPrice = totalCartPrice.add(totalItemPrice);

            tempCartItem.add(cartItemBasicResponse);
        }

        response.setItems(tempCartItem);
        response.setTotalItems(response.getItems().size());
        response.setTotalPrices(totalCartPrice.setScale(2, RoundingMode.HALF_UP));

        return response;
    }
}

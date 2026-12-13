package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payLoad.CartDTO;
import com.ecommerce.project.payLoad.ProductDTO;
import com.ecommerce.project.repositories.CartItemRepository;
import com.ecommerce.project.repositories.CartRepository;
import com.ecommerce.project.repositories.ProductRepository;
import com.ecommerce.project.util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    CartRepository cartRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        //find existing cart or create one
         Cart cart=createCart();

        // Retrive Product Details
        Product product= productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("Product","productId",productId));

        //perform validations
        CartItem cartItem= cartItemRepository.findCartItemByProductIdandCartId(cart.getCartId(),productId);
        if(cartItem!=null){
            throw new APIException("Product " + product.getProductName() + " already exists");
        }
        if(product.getQuantity()==0){
            throw new APIException("Product " + product.getProductName() + " is not available");
        }
        if(product.getQuantity()<quantity){
            throw new APIException("Please, make an order of the" + product.getProductName()
                    + "less than or equal to the quantity" + product.getQuantity() +".");
        }

        //create cart itrm
        CartItem newCartItem=new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(quantity);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getSpecialPrice());
        cartItemRepository.save(newCartItem);
        //save cart item

         product.setQuantity(product.getQuantity());
         cart.setTotalPrice(cart.getTotalPrice()+(product.getSpecialPrice()*quantity));
         cartRepository.save(cart);


        //Return updated cart
       CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
       List<CartItem> cartItems=cart.getCartItems();
        Stream<ProductDTO> productDTOStream=cartItems.stream()
                .map(item ->{
                    ProductDTO productDTO=modelMapper.map(item.getProduct(),ProductDTO.class);
                    productDTO.setQuantity(item.getQuantity());
                    return productDTO;
                });
        cartDTO.setProducts(productDTOStream.toList());
        return cartDTO;
    }

    @Override
    public List<CartDTO> getAllCarts() {

        List<Cart> carts=cartRepository.findAll();
        if(carts.isEmpty()){
            throw new APIException("No carts found");
        }
        List<CartDTO> cartDTOS= carts.stream()
                .map(c-> {
                    CartDTO cartdto=modelMapper.map(c, CartDTO.class);
                    List<ProductDTO> products=c.getCartItems().stream()
                            .map(p-> {
                                ProductDTO productDTO= modelMapper.map(p.getProduct(), ProductDTO.class);
                                productDTO.setQuantity(p.getQuantity());
                                return productDTO;
                            }).toList();
                    cartdto.setProducts(products);
                    return cartdto;
                }).toList();
        return cartDTOS;
    }

    @Override
    public CartDTO getCart(String emailId, Long cartID) {
        Cart cart=cartRepository.findCartByEmailAndCartId(emailId,cartID);
        if (cart==null){
            throw new ResourceNotFoundException("Cart","Cart Id",cartID);
        }

        CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
        cart.getCartItems().forEach(item->{item.getProduct().setQuantity(item.getQuantity());});
        List<ProductDTO> products=cart.getCartItems().stream()
                .map(p->modelMapper.map(p.getProduct(),ProductDTO.class)).toList();
        cartDTO.setProducts(products);

        return cartDTO;
    }

    @Transactional
    @Override
    public CartDTO updateProductQuantityInCart(Long productId, Integer quantity) {
        String emailId=authUtil.loggedInEmail();
        Cart userCart=cartRepository.findCartByEmail(emailId);
         Long userCartId=userCart.getCartId();
         Cart cart=cartRepository.findById(userCartId)
                 .orElseThrow(()-> new ResourceNotFoundException("Cart","CartId",userCartId));
        Product product= productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("Product","productId",productId));
        if(product.getQuantity()==0){
            throw new APIException("Product " + product.getProductName() + " is not available");
        }
        if(product.getQuantity()<quantity){
            throw new APIException("Please, make an order of the" + product.getProductName()
                    + "less than or equal to the quantity" + product.getQuantity() +".");
        }

        CartItem cartItem=cartItemRepository.findCartItemByProductIdandCartId(userCartId,productId);
        if(cartItem==null){
            throw new APIException("Product " + product.getProductName() + " is not available");
        }

        int newQuantity=cartItem.getQuantity()+ quantity;
        if(newQuantity<0){
            throw new APIException("The resulting quantity cannot be negative");
        }

        if (newQuantity == 0){
          deleteProductFromCart(userCartId,productId);
        }else {
            cartItem.setProductPrice(product.getSpecialPrice());
            cartItem.setQuantity(product.getQuantity() + quantity);
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProductPrice() * quantity));
            cartRepository.save(cart);
        }
        CartItem updateItem=cartItemRepository.save(cartItem);
        if(updateItem.getQuantity()==0){
            cartItemRepository.deleteById(updateItem.getCartItemId());
        }

        CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems=cart.getCartItems();
        Stream<ProductDTO> productDTOS=cartItems.stream()
                .map(item->{
                    ProductDTO productDTO=modelMapper.map(item.getProduct(),ProductDTO.class);
                    productDTO.setQuantity(item.getQuantity());
                    return productDTO;
                });
         cartDTO.setProducts(productDTOS.toList());

        return cartDTO;
    }

    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart","CartId",cartId));
        CartItem cartItem=cartItemRepository.findCartItemByProductIdandCartId(cartId,productId);
        if(cartItem==null){
            throw new ResourceNotFoundException("Product","Product Id",productId);
        }
        cart.setTotalPrice(cart.getTotalPrice()-(cartItem.getProductPrice()*cartItem.getQuantity()));

        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId,productId);


        return "Product " + cartItem.getProduct().getProductName() + " has been deleted";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart","CartId",cartId));
        Product product= productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("Product","productId",productId));

        CartItem cartItem=cartItemRepository.findCartItemByProductIdandCartId(cartId,productId);
        if(cartItem==null){
            throw  new APIException("Product "+ product.getProductName()+ " not availabe in the cart!!");
        }

        double cartPrice=cart.getTotalPrice() -
                (cartItem.getProductPrice()*cartItem.getQuantity());

        cartItem.setProductPrice(product.getSpecialPrice());
        cart.setTotalPrice(cartPrice +(cartItem.getProductPrice()*cartItem.getQuantity()));
        cartItem=cartItemRepository.save(cartItem);

    }

    private Cart createCart() {
        Cart UserCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if(UserCart != null) {
          return UserCart;
        }
        Cart cart = new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart = cartRepository.save(cart);
        return newCart;
    }
}



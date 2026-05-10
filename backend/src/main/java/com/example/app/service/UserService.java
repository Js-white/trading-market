package com.example.app.service;

import com.example.app.dto.request.LoginRequest;
import com.example.app.dto.request.RegisterRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.UserResponse;
import com.example.app.entity.User;
import com.example.app.repository.RoleRepository;
import com.example.app.repository.UserRepository;
import com.example.app.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public ApiResponse<UserResponse> register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ApiResponse.error(400, "用户名已存在");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error(400, "邮箱已被注册");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return ApiResponse.error(400, "两次输入的密码不一致");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setRoleId(2L);
        user.setStatus(1);

        User savedUser = userRepository.save(user);

        String roleName = roleRepository.findById(savedUser.getRoleId())
                .map(r -> r.getName())
                .orElse("USER");

        String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getUsername(), roleName);

        UserResponse response = new UserResponse();
        response.setId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setEmail(savedUser.getEmail());
        response.setPhone(savedUser.getPhone());
        response.setNickname(savedUser.getNickname());
        response.setRoleName(roleName);
        response.setToken(token);

        return ApiResponse.success("注册成功", response);
    }

    public ApiResponse<UserResponse> login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        if (!userOptional.isPresent()) {
            return ApiResponse.error(400, "用户名或密码错误");
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.error(400, "用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            return ApiResponse.error(400, "用户已被禁用");
        }

        String roleName = roleRepository.findById(user.getRoleId())
                .map(r -> r.getName())
                .orElse("USER");

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), roleName);

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRoleName(roleName);
        response.setToken(token);

        return ApiResponse.success("登录成功", response);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public ApiResponse<UserResponse> getCurrentUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (!userOptional.isPresent()) {
            return ApiResponse.error(404, "用户不存在");
        }

        User user = userOptional.get();
        String roleName = roleRepository.findById(user.getRoleId())
                .map(r -> r.getName())
                .orElse("USER");

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRoleName(roleName);

        return ApiResponse.success(response);
    }

    public ApiResponse<UserResponse> updateProfile(Long userId, User userUpdate) {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (!userOptional.isPresent()) {
            return ApiResponse.error(404, "用户不存在");
        }

        User user = userOptional.get();
        
        if (userUpdate.getNickname() != null) {
            user.setNickname(userUpdate.getNickname());
        }
        if (userUpdate.getEmail() != null) {
            if (!user.getEmail().equals(userUpdate.getEmail()) && userRepository.existsByEmail(userUpdate.getEmail())) {
                return ApiResponse.error(400, "邮箱已被使用");
            }
            user.setEmail(userUpdate.getEmail());
        }
        if (userUpdate.getPhone() != null) {
            user.setPhone(userUpdate.getPhone());
        }
        if (userUpdate.getAvatar() != null) {
            user.setAvatar(userUpdate.getAvatar());
        }

        User savedUser = userRepository.save(user);
        
        String roleName = roleRepository.findById(savedUser.getRoleId())
                .map(r -> r.getName())
                .orElse("USER");

        UserResponse response = new UserResponse();
        response.setId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setEmail(savedUser.getEmail());
        response.setPhone(savedUser.getPhone());
        response.setNickname(savedUser.getNickname());
        response.setAvatar(savedUser.getAvatar());
        response.setRoleName(roleName);

        return ApiResponse.success("更新成功", response);
    }
}
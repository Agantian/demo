/*
 * Copyright 2013-2018 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.demo.demos.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.lang.reflect.Array;
import java.util.Arrays;

/**
 * @author <a href="mailto:chenxilzx1@gmail.com">theonefx</a>
 */
@Controller
public class BasicController {

    // http://127.0.0.1:8080/hello?name=lisi
    @RequestMapping("/hello")
    @ResponseBody
    public  String hello(@RequestParam(name = "name", defaultValue = "unknown user") String name) {
        if (name.equals("theonefx")) {
            return "Hello " + name + ", you are a good boy!";

        }
        name = DataStructure.test();
        test1();
        test2();
        test3();

        User user = new User();
        System.out.println(user);
        user = tryCatch();
        System.out.println(user);


        return "Hello " + name;






    }


    public User  tryCatch(){
        User user = new User();
        user.setName("lilei");

        try {
            return user; // 暂存 user 对象的引用（指向 age=10 的对象）
        } catch (Exception e) {
            user.setName("zhansan");
            return user;
        } finally {
            user.setName("wangwu");  // 修改对象的属性（引用地址未变）
            System.out.println("finally 块修改后 age = " + user.getName());
            user = null;
        }

    }



    public void test1() {
      /*  int[] arr = new int[17];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = i;
        }*/
        int[] arr = {1,2,2,3,3,3,4,4,4,4,3,3,3,3,3,3,3};

        int maxSum = 0;
        int maxValue= 0;

        int currentSum =0;
        int currentValue =0;

        for (int i = 0; i < arr.length; i++) {
             if(i == 0) {
                 currentSum = arr[i];
                 currentValue =arr[i];
             } else {
                if(arr[i] == currentValue) {
                    currentSum+=arr[i];
                } else {
                    if(currentSum > maxSum ) {
                        maxSum = currentSum;
                        maxValue = currentValue;
                    }
                    currentValue = arr[i];
                    currentSum = arr[i];
                }
             }
        }

        if(maxSum < currentSum) {
            maxSum = currentSum;
            maxValue = currentValue;
        }

        System.out.println(maxValue+"_"+maxSum);
        System.out.println(maxValue+"_"+maxSum);

    }

    public void test2() {
      /*  int[] arr = new int[17];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = i;
        }*/
        int[] arr = {1,2,2,3,3,3,4,4,4,4,3,3,3,3,3,3,3};

        int maxCount = 0;
        int maxCountValue = 0;

        int currentCount =0;
        int currentCountValue =0;

        for (int i = 0; i < arr.length; i++) {
            if(i == 0) {
                currentCountValue = arr[i];
                currentCount =1;
            } else {
                if(arr[i] == currentCountValue) {
                    currentCount++;
                } else {
                    if(currentCount > maxCount) {
                        maxCount = currentCount;
                        maxCountValue = currentCountValue;
                    }
                    currentCountValue = arr[i];
                    currentCount = 1;
                }
            }
        }

        if(maxCount < currentCount) {
            maxCount = currentCount;
            maxCountValue = currentCountValue;
        }

        System.out.println(maxCountValue+"_"+maxCount);
        System.out.println(maxCountValue+"_"+maxCount);

    }


    public void test3() {
      /*  int[] arr = new int[17];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = i;
        }*/
        //从一个数组中删掉某个值。要求不使用额外空间，而在这个数组的原地删除，在数组末尾补零
        int[] arr = {1,2,2,3,3,3,4,4,4,4,3,3,3,3,3,3,3};
        int index = 3;
        int j = 0;
        for(int i = 0; i < arr.length; i++) {
            if(j>=arr.length)
            {
                arr[i] = 0;
            }else {
               if(arr[j] == index){
                   j++;
                   i--;
               }else {
                   arr[i] = arr[j];
                   j++;
               }


            }
        }

        System.out.println(Arrays.toString(arr));

    }

    // http://127.0.0.1:8080/hello?name=lisi
    @RequestMapping("/hello1")
    @ResponseBody
    public String hello1(@RequestParam(name = "name", defaultValue = "unknown user") String name) {
        if (name.equals("theonefx")) {
            return "Hello " + name + ", you are a good boy!";

        }
        name = DataStructure.test();
        return "Hello " + name;


    }

    // http://127.0.0.1:8080/user
    @RequestMapping("/user")
    @ResponseBody
    public User user() {
        User user = new User();
        user.setName("theonefx");
        //user.setAge(666);
        return user;
    }

    // http://127.0.0.1:8080/save_user?name=newName&age=11
    @RequestMapping("/save_user")
    @ResponseBody
    public String saveUser(User u) {
        return "user will save: name=" + u.getName() + ", age=" + u.getAge();
    }

    // http://127.0.0.1:8080/html
    @RequestMapping("/html")
    public String html(){
        return "index.html";
    }

    @ModelAttribute
    public void parseUser(@RequestParam(name = "name", defaultValue = "unknown user") String name
            , @RequestParam(name = "age", defaultValue = "12") Integer age, User user) {
        user.setName("zhangsan");
        //user.setAge(18);
    }
}

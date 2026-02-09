import React, { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { login, type ApiErrorData, type ILoginRequestData } from "@/lib/http";
import { useMutation } from "@tanstack/react-query";
import type { AxiosResponse } from "axios";
import { router } from "@/main";

export default function Login() {
  const { data, error, isPending, mutate } = useMutation<
    AxiosResponse<string>,
    ApiErrorData,
    ILoginRequestData
  >({
    mutationFn: login,
    onSuccess: (data) => {
      localStorage.setItem("access-token", data.data);
      router.navigate("/");
    },
  });

  const handleLogin = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const obj = Object.fromEntries(
      formData.entries(),
    ) as unknown as ILoginRequestData;
    mutate(obj);
  };

  return (
    <div className="flex items-center justify-center">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-2xl text-center">EventTix Login</CardTitle>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleLogin} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="username">Username</Label>
              <Input
                id="username"
                type="text"
                placeholder="your username"
                name="username"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="password">Password</Label>
              <Input id="password" type="password" name="password" />
            </div>
            <Button
              type="submit"
              className="w-full cursor-pointer"
              disabled={isPending}
            >
              Log in
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}

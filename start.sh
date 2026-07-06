#!/bin/bash

echo "======================================"
echo "  小区非机动车停车棚充电桩管理系统"
echo "======================================"
echo ""

if [ -f .env ]; then
    export $(cat .env | grep -v '^#' | xargs)
fi

docker-compose up -d --build

echo ""
echo "服务启动中，请稍候..."
sleep 30

echo ""
echo "======================================"
echo "  服务启动完成！"
echo "======================================"
echo ""
echo "前端访问地址: http://localhost:${FRONTEND_PORT:-3008}"
echo "后端API地址:  http://localhost:${BACKEND_PORT:-8088}"
echo "MySQL端口:    ${MYSQL_PORT:-3309}"
echo "Redis端口:    ${REDIS_PORT:-6380}"
echo ""
echo "======================================"
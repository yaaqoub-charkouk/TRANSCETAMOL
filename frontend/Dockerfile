FROM node:22-alpine

WORKDIR /app

# Enable pnpm
RUN corepack enable

COPY package.json pnpm-lock.yaml* ./

RUN pnpm install --ignore-scripts

COPY . .

RUN pnpm build

EXPOSE 4173

CMD ["pnpm", "preview", "--host"]

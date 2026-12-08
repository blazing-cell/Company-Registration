
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from conversation_service import ConversationService


app = FastAPI(title="CompanyHub AI API")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:4200"],
    allow_credentials=True,
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type", "Authorization"],
)

conversation_service = ConversationService()


class ChatRequest(BaseModel):
    message: str


class ChatResponse(BaseModel):
    reply: str
    action: str = "NONE"
    companies: list[dict] = Field(default_factory=list)


@app.get("/api/ai/health")
def health_check():
    return {"status": "ok"}


@app.post("/api/ai/chat", response_model=ChatResponse)
def chat(request: ChatRequest):
    message = request.message.strip()

    if not message:
        raise HTTPException(
            status_code=400,
            detail="Message cannot be empty.",
        )

    try:
        result = conversation_service.ask_for_api(message)
        return ChatResponse(**result)

    except Exception:
        raise HTTPException(
            status_code=500,
            detail="The AI assistant could not process the request.",
        )

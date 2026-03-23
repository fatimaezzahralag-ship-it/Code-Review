import jwt
from typing import Optional


async def verify_jwt_token(token: str) -> Optional[str]:
    try:
        from app.core.config import Settings
        settings = Settings()

        payload = jwt.decode(
            token,
            settings.JWT_SECRET,
            algorithms=["HS512"]
        )
        user_id = payload.get("sub")

        return user_id if user_id else None

    except Exception as e:
        return None

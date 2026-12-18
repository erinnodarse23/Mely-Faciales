UPDATE resena_fotos SET url = '/media/' || url WHERE url NOT LIKE '/media/%';

UPDATE servicios SET imagen_url = '/media/' || imagen_url WHERE imagen_url IS NOT NULL AND imagen_url NOT LIKE '/media/%';

UPDATE servicios SET video_url = '/media/' || video_url WHERE video_url IS NOT NULL AND video_url NOT LIKE '/media/%';

UPDATE sobre_mi SET foto_url = '/media/' || foto_url WHERE foto_url IS NOT NULL AND foto_url NOT LIKE '/media/%';

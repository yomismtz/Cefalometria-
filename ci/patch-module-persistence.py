from pathlib import Path

root = Path("source-web/clients/web/src")

def inject(path, anchor, block):
    p = root / path
    s = p.read_text()
    if "yom:serialize-module" in s:
        return
    if anchor not in s:
        raise SystemExit(f"Persistence anchor not found in {path}")
    p.write_text(s.replace(anchor, anchor + block, 1))

common = r"""
  useEffect(() => {
    const serialize = async () => {
      const imageDataUrl = (image) => {
        if (!image || !image.complete || !image.naturalWidth) return "";
        const canvas = document.createElement("canvas");
        canvas.width = image.naturalWidth; canvas.height = image.naturalHeight;
        const ctx = canvas.getContext("2d");
        if (!ctx) return "";
        ctx.drawImage(image, 0, 0);
        const data = canvas.toDataURL("image/jpeg", 0.92);
        canvas.width = 0; canvas.height = 0;
        return data;
      };
      return null;
    };
    const onSerialize = async (event) => {
      try { event.detail?.resolve?.(await serialize()); }
      catch (error) { event.detail?.reject?.(error); }
    };
    const onRestore = (event) => {
      const data = event.detail;
      if (!data || data.kind !== "MODULE_KIND") return;
      restore(data.state || {});
    };
    window.addEventListener("yom:serialize-module", onSerialize);
    window.addEventListener("yom:restore-module", onRestore);
    return () => {
      window.removeEventListener("yom:serialize-module", onSerialize);
      window.removeEventListener("yom:restore-module", onRestore);
    };
  }, [STATE_DEPS]);
"""

inject("Cephalometry.tsx", '  const placed=Object.keys(points).length;', r"""
  useEffect(() => {
    const onSerialize = (event: any) => {
      try {
        let imageDataUrl = "";
        if (imageRef.current?.complete && imageRef.current.naturalWidth) {
          const canvas = document.createElement("canvas");
          canvas.width = imageRef.current.naturalWidth; canvas.height = imageRef.current.naturalHeight;
          canvas.getContext("2d")?.drawImage(imageRef.current, 0, 0);
          imageDataUrl = canvas.toDataURL("image/jpeg", 0.92);
          canvas.width = 0; canvas.height = 0;
        }
        event.detail?.resolve?.({ kind: "cephalometry", state: { fileName, imageDataUrl, imageSize, points, selected, zoom, calibrationPoints, knownDistance, pxPerMm, ageYears, sex, finalized } });
      } catch (error) { event.detail?.reject?.(error); }
    };
    const onRestore = (event: any) => {
      const data = event.detail;
      if (data?.kind !== "cephalometry" || !data.state) return;
      const s = data.state;
      setFileName(s.fileName || ""); setPoints(s.points || {}); setSelected(s.selected || "S");
      setZoom(Number(s.zoom) || 0.7); setCalibrationPoints(s.calibrationPoints || []);
      setKnownDistance(s.knownDistance || "10"); setPxPerMm(s.pxPerMm ?? null);
      setAgeYears(s.ageYears || ""); setSex(s.sex || ""); setFinalized(Boolean(s.finalized));
      if (s.imageDataUrl) {
        const image = new Image();
        image.onload = () => { imageRef.current = image; setImageSize({width:image.naturalWidth,height:image.naturalHeight}); setImageUrl(s.imageDataUrl); setError(""); };
        image.onerror = () => setError("No se pudo restaurar la radiografía guardada.");
        image.src = s.imageDataUrl;
      } else { setImageUrl(""); setImageSize(null); }
    };
    window.addEventListener("yom:serialize-module", onSerialize);
    window.addEventListener("yom:restore-module", onRestore);
    return () => { window.removeEventListener("yom:serialize-module", onSerialize); window.removeEventListener("yom:restore-module", onRestore); };
  }, [fileName,imageSize,points,selected,zoom,calibrationPoints,knownDistance,pxPerMm,ageYears,sex,finalized]);
""")

inject("DentalAge.tsx", '  const highestFishman=useMemo(()=>{let highest=0;for(let i=1;i<=11;i++){if(fishman[String(i)]==="Presente")highest=i;}return highest;},[fishman]);', r"""
  useEffect(() => {
    const onSerialize = (event: any) => event.detail?.resolve?.({ kind: "dental-age", state: { study, reportFormat, sex, stages, birthDate, examDate, eruption, notes, dentalImage, carpalImage, gpPlate, gpAge, gpNotes, gpConfirmed, fishman, carpalNotes, carpalSide, cervicalImage, cervicalStage, cervicalMorphology, cervicalNotes } });
    const onRestore = (event: any) => {
      const data = event.detail; if (data?.kind !== "dental-age" || !data.state) return;
      const s = data.state; setStudy(s.study || "select"); setReportFormat(s.reportFormat || "pdf");
      setSex(s.sex || "Femenino"); setStages(s.stages || {}); setBirthDate(s.birthDate || "");
      setExamDate(s.examDate || ""); setEruption(s.eruption || {}); setNotes(s.notes || "");
      setDentalImage(s.dentalImage || ""); setCarpalImage(s.carpalImage || "");
      setGpPlate(s.gpPlate || ""); setGpAge(s.gpAge || ""); setGpNotes(s.gpNotes || "");
      setGpConfirmed(Boolean(s.gpConfirmed)); setFishman(s.fishman || {});
      setCarpalNotes(s.carpalNotes || ""); setCarpalSide(s.carpalSide || "Izquierda");
      setCervicalImage(s.cervicalImage || ""); setCervicalStage(s.cervicalStage || "");
      setCervicalMorphology(s.cervicalMorphology || {c2:"",c3:"",c4:"",c3Shape:"",c4Shape:""});
      setCervicalNotes(s.cervicalNotes || "");
    };
    window.addEventListener("yom:serialize-module", onSerialize); window.addEventListener("yom:restore-module", onRestore);
    return () => { window.removeEventListener("yom:serialize-module", onSerialize); window.removeEventListener("yom:restore-module", onRestore); };
  }, [study,reportFormat,sex,stages,birthDate,examDate,eruption,notes,dentalImage,carpalImage,gpPlate,gpAge,gpNotes,gpConfirmed,fishman,carpalNotes,carpalSide,cervicalImage,cervicalStage,cervicalMorphology,cervicalNotes]);
""")

inject("Panoramic.tsx", '  const completed = useMemo(() => REVIEW.filter((item) => Boolean(answers[item.id])).length, [answers]);', r"""
  useEffect(() => {
    const onSerialize = (event: any) => event.detail?.resolve?.({ kind: "panoramic", state: { analysisType,fileName,photoDataUrl,imageSize,answers,details,presentTeeth,observations,conclusion,status,format } });
    const onRestore = (event: any) => {
      const data=event.detail; if(data?.kind!=="panoramic"||!data.state)return; const s=data.state;
      setAnalysisType(s.analysisType||"select");setFileName(s.fileName||"");setPhotoDataUrl(s.photoDataUrl||"");
      setImageSize(s.imageSize||null);setAnswers(s.answers||{});setDetails(s.details||{});
      setPresentTeeth(s.presentTeeth||[]);setObservations(s.observations||"");setConclusion(s.conclusion||"");
      setStatus(s.status||"En proceso");setFormat(s.format||"pdf");setError("");
    };
    window.addEventListener("yom:serialize-module",onSerialize);window.addEventListener("yom:restore-module",onRestore);
    return()=>{window.removeEventListener("yom:serialize-module",onSerialize);window.removeEventListener("yom:restore-module",onRestore);};
  },[analysisType,fileName,photoDataUrl,imageSize,answers,details,presentTeeth,observations,conclusion,status,format]);
""")

inject("ModelAnalysis.tsx", '  const canExport=Object.values(images).some(Boolean);', r"""
  useEffect(() => {
    const onSerialize = async (event: any) => {
      try {
        const storedImages: Record<string, any> = {};
        await Promise.all(Object.entries(images).map(async ([key, info]) => {
          if (!info) return;
          const imageUrl = await new Promise<string>((resolve) => {
            const img = new Image(); img.onload = () => {
              const canvas=document.createElement("canvas");canvas.width=img.naturalWidth;canvas.height=img.naturalHeight;
              canvas.getContext("2d")?.drawImage(img,0,0);const value=canvas.toDataURL("image/jpeg",0.92);
              canvas.width=0;canvas.height=0;resolve(value);
            }; img.onerror=()=>resolve(""); img.src=info.url;
          });
          storedImages[key]={...info,url:imageUrl};
        }));
        event.detail?.resolve?.({kind:"models",state:{method,view,images:storedImages,points,traces,selected,zoom,sex,calibration,calibrationPoints,knownDistanceMm,observations,conclusion,reportFormat}});
      } catch(error) { event.detail?.reject?.(error); }
    };
    const onRestore=(event:any)=>{
      const data=event.detail;if(data?.kind!=="models"||!data.state)return;const s=data.state;
      setMethod(s.method||"little");setView(s.view||"lower");setImages(s.images||{});
      setPoints(s.points||EMPTY_POINTS);setTraces(s.traces||EMPTY_TRACES);setSelected(s.selected||LITTLE_CONTACTS[0].a);
      setZoom(Number(s.zoom)||0.7);setSex(s.sex||"Seleccionar");setCalibration(s.calibration||{});
      setCalibrationPoints(s.calibrationPoints||[]);setKnownDistanceMm(s.knownDistanceMm||"10");
      setObservations(s.observations||"");setConclusion(s.conclusion||"");setReportFormat(s.reportFormat||"pdf");setError("");
    };
    window.addEventListener("yom:serialize-module",onSerialize);window.addEventListener("yom:restore-module",onRestore);
    return()=>{window.removeEventListener("yom:serialize-module",onSerialize);window.removeEventListener("yom:restore-module",onRestore);};
  },[method,view,images,points,traces,selected,zoom,sex,calibration,calibrationPoints,knownDistanceMm,observations,conclusion,reportFormat]);
""")

inject("main.tsx", '  const canComplete = missingPhotoPoints.length === 0 && pendingVisualFields.length === 0;', r"""
  useEffect(() => {
    const onSerialize=(event:any)=>{
      try{
        let imageDataUrl="";
        if(imageRef.current?.complete&&imageRef.current.naturalWidth){
          const canvas=document.createElement("canvas");canvas.width=imageRef.current.naturalWidth;canvas.height=imageRef.current.naturalHeight;
          canvas.getContext("2d")?.drawImage(imageRef.current,0,0);imageDataUrl=canvas.toDataURL("image/jpeg",0.92);canvas.width=0;canvas.height=0;
        }
        if(screen!=="photo") return; event.detail?.resolve?.({kind:"photo",state:{screen,mode,imageDataUrl,fileName,imageSize,zoom,points,selectedPoint,activePoint,visualValues,observations,conclusion,status,reportFormat,paletteId,fontSize,fontChoice,fontBold,fontItalic,colorVisionMode,pdfTypeface}});
      }catch(error){event.detail?.reject?.(error);}
    };
    const onRestore=(event:any)=>{
      const data=event.detail;if(data?.kind!=="photo"||!data.state)return;const s=data.state;setScreen("photo");
      setMode(s.mode||"facial_frontal");setFileName(s.fileName||"");setImageSize(s.imageSize||null);
      setZoom(Number(s.zoom)||0.7);setPoints(s.points||{});setSelectedPoint(s.selectedPoint||"");setActivePoint(s.activePoint||"");
      setVisualValues(s.visualValues||{});setObservations(s.observations||"");setConclusion(s.conclusion||"");
      setStatus(s.status||"En proceso");setReportFormat(s.reportFormat||"pdf");setPaletteId(s.paletteId||"colibri");
      setFontSize(Number(s.fontSize)||16);setFontChoice(s.fontChoice||"inter");setFontBold(Boolean(s.fontBold));setFontItalic(Boolean(s.fontItalic));
      setColorVisionMode(s.colorVisionMode||"standard");setPdfTypeface(s.pdfTypeface||"helvetica");
      if(s.imageDataUrl){const image=new Image();image.onload=()=>{imageRef.current=image;setImageUrl(s.imageDataUrl);setImageSize({width:image.naturalWidth,height:image.naturalHeight});setImageError("");};image.onerror=()=>setImageError("No se pudo restaurar la fotografía guardada.");image.src=s.imageDataUrl;}
      else{setImageUrl("");setImageSize(null);}
    };
    window.addEventListener("yom:serialize-module",onSerialize);window.addEventListener("yom:restore-module",onRestore);
    return()=>{window.removeEventListener("yom:serialize-module",onSerialize);window.removeEventListener("yom:restore-module",onRestore);};
  },[screen,mode,fileName,imageSize,zoom,points,selectedPoint,activePoint,visualValues,observations,conclusion,status,reportFormat,paletteId,fontSize,fontChoice,fontBold,fontItalic,colorVisionMode,pdfTypeface]);
""")
print("Added module-level serialization and restoration hooks for all five analysis modules.")
